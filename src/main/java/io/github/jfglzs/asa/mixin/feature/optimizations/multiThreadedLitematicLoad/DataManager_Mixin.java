package io.github.jfglzs.asa.mixin.feature.optimizations.multiThreadedLitematicLoad;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fi.dy.masa.litematica.data.DataManager;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.LitematicaLoadCompat;
import io.github.jfglzs.asa.utils.ThreadUtils;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DataManager.class)
public class DataManager_Mixin {
    @WrapMethod(
            method = "load"
    )
    //~ if >= 26.4 'static void' -> 'void' {
    private static void load(Operation<Void> original) {
    //~}
        if (Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() && !LitematicaLoadCompat.isNativeAsyncLoad()) {
            ThreadUtils.runAsync(original::call);
        }
        else {
            original.call();
        }
    }

    @WrapMethod(
            method = "fromJson"
    )
    private void fromJson(JsonObject obj, Operation<Void> original) {
        if (!Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() || LitematicaLoadCompat.isNativeAsyncLoad()) {
            original.call(obj);
            return;
        }

        synchronized (this) {
            original.call(obj);
        }
    }
}
