package io.github.jfglzs.asa.mixin.feature.disables.disablePlayerTabOverlayBackGround;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.jfglzs.asa.config.Configs;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlay_Mixin {
    @WrapOperation(
            //? if >= 26.4 {
            /*method = "extractContents",
            *///?} elif >= 26.1 {
            method = "extractRenderState",
            //?} else {
            /*method = "render",
            *///?}
            //~ if >=26.1 'GuiGraphics' -> 'GuiGraphicsExtractor' {
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
            )
    )

    private void fill(net.minecraft.client.gui.GuiGraphicsExtractor instance, int x1, int y1, int x2, int y2, int color,
                      Operation<Void> original) {
            //~}
        if (! Configs.Disables.DISABLE_PLAYER_LIST_HUD_BACKGROUND.getBooleanValue())
            original.call(instance, x1, y1, x2, y2, color);
    }
}
