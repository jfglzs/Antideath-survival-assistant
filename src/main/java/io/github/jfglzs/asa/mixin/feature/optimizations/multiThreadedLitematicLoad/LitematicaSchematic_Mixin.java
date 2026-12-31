package io.github.jfglzs.asa.mixin.feature.optimizations.multiThreadedLitematicLoad;

//? if > 1.21.1 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.AsyncLoadContext;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.ProgressBar;
import io.github.jfglzs.asa.utils.ThreadUtils;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Mixin(LitematicaSchematic.class)
public abstract class LitematicaSchematic_Mixin {
    @Unique private volatile RegionInfo asa$curRegion = null;

    @WrapMethod(
            method = "convertTileEntities_to_1_20_5"
    )
    private Map<?, ?> convertTileEntities_to_1_20_5(Map<?, ?> oldTE, int minecraftDataVersion, Operation<Map<?, ?>> original) {
        if (!Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() || oldTE.isEmpty())
            return original.call(oldTE, minecraftDataVersion);

        var list = new ArrayList<>(oldTE.entrySet());
        var results = new ConcurrentHashMap<>(oldTE.size());
        int threads = Math.max(1, Math.min(Configs.Optimizations.ASYNC_LITEMATICA_LOAD_THREAD_AMOUNT.getIntegerValue(), list.size()));
        int batchSize = Math.max(1, (list.size() + threads - 1) / threads);
        boolean trackProgress = AsyncLoadContext.isActive();

        ThreadUtils.parallel(list, threads, batchSize, entries -> {
            if (trackProgress) {
                AsyncLoadContext.begin();
            }
            try {
                var result = new HashMap<>();
                entries.forEach(entry -> result.put(entry.getKey(), entry.getValue()));
                results.putAll(original.call(result, minecraftDataVersion));
            }
            finally {
                if (trackProgress) {
                    AsyncLoadContext.end();
                }
            }
        });

        return results;
    }

    @WrapOperation(
            method = "convertTileEntities_to_1_20_5",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/apache/logging/log4j/Logger;info(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"
            )
    )
    void info(Logger instance, String s, Object ob1, Object ob2, Operation<?> original) {
        if (!Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue())
            instance.info(s, ob1, ob2);
    }

    @Inject(
            method = {"readSubRegionsFromData", "readSubRegionsFromNBT"},
            at = @At(
                    value = "INVOKE",
                    target = "Lfi/dy/masa/litematica/schematic/LitematicaSchematic;convertTileEntities_to_1_20_5(Ljava/util/Map;I)Ljava/util/Map;"
            )
    )
    private void asa$startRegionProgress(CallbackInfo ci,
                                         @Local(name = "regionName") String regionName,
                                         @Local(name = "tiles") Map<?, ?> tiles) {
        if (Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() && AsyncLoadContext.isActive() && tiles != null) {
            asa$curRegion = new RegionInfo(regionName, tiles.size(), new AtomicInteger(0), new AtomicLong(0));
        }
    }

    @Inject(
            method = "convertTileEntities_to_1_20_5",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                    shift = At.Shift.AFTER
            )
    )
    private void convertTileEntities_to_1_20_5(CallbackInfoReturnable<?> cir) {
        asa$updateProgress();
    }

    @Unique
    private void asa$updateProgress() {
        if (!Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() || !AsyncLoadContext.isActive())
            return;

        RegionInfo region = asa$curRegion;

        if (region == null || region.total() <= 0)
            return;

        int current = region.cur().incrementAndGet();
        if (current > region.total())
            return;

        long now = System.currentTimeMillis();
        long last = region.lastUpdate().get();
        if (current < region.total() && (now - last < 50 || !region.lastUpdate().compareAndSet(last, now)))
            return;

        double progressValue = (double) current / region.total();
        String progressText = "[ASA] FixingRegion -> [%s]".formatted(region.regionName());
        Component progress = ProgressBar.getProgress(progressValue, progressText);
        MCUtils.executeTask(() -> ChatHelper.actionBar(progress));
    }

    static record RegionInfo(String regionName, int total, AtomicInteger cur, AtomicLong lastUpdate) {
    }
}
//?} else {
/*@org.spongepowered.asm.mixin.Mixin(io.github.jfglzs.asa.utils.DummyClass.class)
public abstract class LitematicaSchematic_Mixin {

}
*///?}
