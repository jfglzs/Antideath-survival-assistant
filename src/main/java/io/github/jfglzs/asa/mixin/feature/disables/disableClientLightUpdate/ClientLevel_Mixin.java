package io.github.jfglzs.asa.mixin.feature.disables.disableClientLightUpdate;

//? if >= 26.1 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.jfglzs.asa.config.Configs;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Deque;

@Mixin(ClientLevel.class)
public class ClientLevel_Mixin {
    @Shadow
    @Final
    private Deque<Runnable> lightUpdateQueue;

    @WrapMethod(
            method = "update"
    )
    public void update(Operation<Void> original) {
        if (! Configs.Disables.DISABLE_CLIENT_LIGHT_UPDATE.getBooleanValue()) {
            original.call();
            return;
        }
        this.lightUpdateQueue.clear();
    }
}
//?} else {
/*@org.spongepowered.asm.mixin.Mixin(io.github.jfglzs.asa.utils.DummyClass.class)
public class ClientLevel_Mixin {}
*///?}
