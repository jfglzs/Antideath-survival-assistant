package io.github.jfglzs.asa.mixin.event.screenEvents;

import io.github.jfglzs.asa.feature.boxRestock.BoxRestockMannager;
import io.github.jfglzs.asa.feature.slientItem.SilentItemHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class Minecraft_Mixin {
    @Inject(
            method = {"setScreen", "setScreenAndShow"},
            at = @At("TAIL"),
            cancellable = true
    )
    private void setScreen(Screen screen, CallbackInfo ci) {
        if (screen instanceof AbstractContainerScreen && (BoxRestockMannager.context != null || SilentItemHelper.isOpeningBox))
            ci.cancel();
        //? if < 26.2 {
        /*io.github.jfglzs.asa.events.OpenScreenEvent.INSTANCE.update(screen);
        *///?}
    }
}
