package io.github.jfglzs.asa.mixin.feature.optimizations.optSignText;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.jfglzs.asa.config.Configs;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SignText.class, priority = 1)
public class SignText_Mixin {
    @Unique private boolean asa$HasText = false;

    @Inject(
            //? if >= 26.3 {
            /*method = "<init>",
            *///?} else {
            method = "<init>([Lnet/minecraft/network/chat/Component;[Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/DyeColor;Z)V",
            //?}
            at = @At("TAIL")
    )
    //~ if >= 26.3 'Component[]' -> 'java.util.List<Component>' {
    private void init(Component[] messages, Component[] filteredMessages, DyeColor color, boolean hasGlowingText, CallbackInfo ci) {
    //~}
        for (Component message : messages) {
            if (! message.getString().isEmpty()) {
                this.asa$HasText = true;
            }
        }
    }

    @WrapMethod(
            method = "hasMessage"
    )
    //~ if >= 26.3 'net.minecraft.world.entity.player.Player arg' -> 'boolean arg' {
    private boolean hasMessage(net.minecraft.world.entity.player.Player arg, Operation<Boolean> original) {
    //~}
        if (Configs.Optimizations.OPT_SIGN_TEXT.getBooleanValue())
                return asa$HasText;

        return original.call(arg);
    }
}
