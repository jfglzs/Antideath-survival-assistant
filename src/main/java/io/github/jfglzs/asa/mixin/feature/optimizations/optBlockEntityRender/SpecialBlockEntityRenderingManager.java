package io.github.jfglzs.asa.mixin.feature.optimizations.optBlockEntityRender;

import io.github.jfglzs.asa.accessor.BlockEntityAccessor;
import io.github.jfglzs.asa.config.Configs;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "fr.madu59.obe.client.renderer.blockentity.SpecialBlockEntityRenderingManager")
public class SpecialBlockEntityRenderingManager {
    @SuppressWarnings("all")
    @Inject(
            method = "shouldSkipRendering",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void shouldSkipRendering(BlockEntity be, CallbackInfoReturnable<Boolean> cir) {
        if (be instanceof BlockEntityAccessor accessor && Configs.Optimizations.BLOCKENTITY_OPTIMIZATION.getBooleanValue())
            cir.setReturnValue(accessor.asa$isEmpty());
    }
}
