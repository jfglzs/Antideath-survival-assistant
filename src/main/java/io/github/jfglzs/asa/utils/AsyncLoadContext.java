package io.github.jfglzs.asa.utils;

public final class AsyncLoadContext {
    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();

    private AsyncLoadContext() {
    }

    public static void begin() {
        Integer depth = DEPTH.get();
        DEPTH.set(depth == null ? 1 : depth + 1);
    }

    public static void end() {
        Integer depth = DEPTH.get();
        if (depth == null || depth <= 1) {
            DEPTH.remove();
        }
        else {
            DEPTH.set(depth - 1);
        }
    }

    public static boolean isActive() {
        Integer depth = DEPTH.get();
        return depth != null && depth > 0;
    }
}
