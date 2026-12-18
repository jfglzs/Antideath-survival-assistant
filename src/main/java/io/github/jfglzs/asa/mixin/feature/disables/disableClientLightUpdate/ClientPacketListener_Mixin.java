package io.github.jfglzs.asa.mixin.feature.disables.disableClientLightUpdate;

//? if >= 26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.jfglzs.asa.config.Configs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public class ClientPacketListener_Mixin {
    @WrapOperation(
            method = "handleLightUpdatePacket",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;queueLightUpdate(Ljava/lang/Runnable;)V"
            )
    )
    private void asa$queueLightUpdate(ClientLevel level, Runnable runnable, Operation<Void> original) {
        if (Configs.Disables.DISABLE_CLIENT_LIGHT_UPDATE.getBooleanValue()) {
            return;
        }
        original.call(level, runnable);
    }
}
//?} else {
/*@org.spongepowered.asm.mixin.Mixin(io.github.jfglzs.asa.utils.DummyClass.class)
public class ClientPacketListener_Mixin {}
*///?}
