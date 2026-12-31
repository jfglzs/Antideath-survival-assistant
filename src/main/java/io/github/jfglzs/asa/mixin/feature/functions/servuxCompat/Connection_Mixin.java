package io.github.jfglzs.asa.mixin.feature.functions.servuxCompat;

//? if >=1.21.11 {
import io.github.jfglzs.asa.feature.servuxCompat.ServuxProtocolCompat;
import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.PacketFlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在客户端进入/离开 PLAY 阶段时挂载/卸载 Servux 协议转换处理器 */
@Mixin(Connection.class)
public abstract class Connection_Mixin {
    @Shadow private Channel channel;
    @Shadow public abstract PacketFlow getReceiving();
    @Shadow public abstract PacketFlow getSending();

    @Unique private final ServuxProtocolCompat asa$servuxCompat = new ServuxProtocolCompat();

    @Inject(method = "setupInboundProtocol", at = @At("TAIL"))
    private <T extends PacketListener> void asa$onInbound(ProtocolInfo<T> info, T listener, CallbackInfo ci) {
        if (this.getReceiving() != PacketFlow.CLIENTBOUND || this.channel == null) return;
        if (info.id() == ConnectionProtocol.PLAY) ServuxProtocolCompat.attach(this.channel.pipeline(), true, this.asa$servuxCompat);
        else { ServuxProtocolCompat.detach(this.channel.pipeline(), true); this.asa$servuxCompat.reset(); }
    }

    @Inject(method = "setupOutboundProtocol", at = @At("TAIL"))
    private void asa$onOutbound(ProtocolInfo<?> info, CallbackInfo ci) {
        if (this.getSending() != PacketFlow.SERVERBOUND || this.channel == null) return;
        if (info.id() == ConnectionProtocol.PLAY) ServuxProtocolCompat.attach(this.channel.pipeline(), false, this.asa$servuxCompat);
        else { ServuxProtocolCompat.detach(this.channel.pipeline(), false); this.asa$servuxCompat.reset(); }
    }
}
//?} else {
/*import io.github.jfglzs.asa.utils.DummyClass;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DummyClass.class)
public class Connection_Mixin {}
*///?}
