package io.github.jfglzs.asa.utils;

import io.github.jfglzs.asa.AsaMod;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ThreadUtils {
    public static final Minecraft MC = Minecraft.getInstance();
    public static final ExecutorService THREAD_POOL = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ASA-TASK");
        t.setDaemon(true);
        return t;
    });

    public static void schedule(int delayMs, Runnable onClient) {
        SCHEDULER.schedule(onClient, delayMs, TimeUnit.MILLISECONDS);
    }

    public static void runOnTaskThread(Runnable toRun) {
        schedule(0, toRun);
    }

    public static <T> void parallel(List<T> list, int threads, int batchSize, Consumer<List<T>> processor) {
        ExecutorService executor = Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r, "ASA-PARALLEL");
            t.setDaemon(true);
            return t;
        });
        boolean interrupted = Thread.interrupted();
        boolean failed = false;

        try {
            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < list.size(); i += batchSize) {
                int from = i;
                int to = Math.min(i + batchSize, list.size());

                futures.add(executor.submit(() -> processor.accept(list.subList(from, to))));
            }

            for (Future<?> future : futures) {
                while (true) {
                    try {
                        future.get();
                        break;
                    }
                    catch (InterruptedException ignored) {
                        // Litematica's daemon handler interrupts threads in WAITING state to wake them;
                        // ignore external interrupts here and keep waiting for subtasks to finish.
                        interrupted = true;
                    }
                    catch (ExecutionException e) {
                        failed = true;
                        for (Future<?> other : futures) {
                            other.cancel(true);
                        }
                        Throwable cause = e.getCause();
                        if (cause instanceof RuntimeException runtimeException) {
                            throw runtimeException;
                        }
                        if (cause instanceof Error error) {
                            throw error;
                        }
                        throw new RuntimeException(cause);
                    }
                }
            }
        }
        finally {
            if (failed) {
                executor.shutdownNow();
            }
            else {
                executor.shutdown();
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static <T> T runOnClientThread(Supplier<T> supplier) {
        Minecraft mc = MCUtils.getMinecraft();
        if (mc.isSameThread())
            return supplier.get();

        CompletableFuture<T> future = new CompletableFuture<>();
        mc.execute(() -> {
            try {
                future.complete(supplier.get());
            }
            catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        return future.join();
    }

    public static Future<?> runAsync(Runnable toRun) {
        return THREAD_POOL.submit(toRun);
    }
}
