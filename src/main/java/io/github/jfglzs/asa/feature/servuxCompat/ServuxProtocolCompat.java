package io.github.jfglzs.asa.feature.servuxCompat;

//? if >=1.21.11 {
import fi.dy.masa.litematica.data.EntityDataManager;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.config.options.ServuxConvertMode;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import net.minecraft.network.protocol.game.GameProtocols;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipException;

/**
 * Servux 协议兼容层（1.21.11+）：
 * 1. Netty 管道拦截 5 个 Servux 通道，支持 AUTO（1-RTT 自动探测）、直传、新转旧；
 * 2. 新转旧时将不支持的投影任务（Fill/Delete）交由 ToolUtils_Mixin 回退为原版指令执行；
 * 3. 提供一键重连，令 Litematica 重新向服务端发起 Servux 握手。
 */
public final class ServuxProtocolCompat {
    private static final String IN_HANDLER = "asa_servux_in";
    private static final String OUT_HANDLER = "asa_servux_out";
    private static final String CH_STRUCT = "servux:structures";
    private static final String CH_HUD = "servux:hud_metadata";
    private static final String CH_ENTITY = "servux:entity_data";
    private static final String CH_LITEMATIC = "servux:litematics";
    private static final String CH_TWEAKS = "servux:tweaks";
    private static final Set<String> CHANNELS = Set.of(CH_STRUCT, CH_HUD, CH_ENTITY, CH_LITEMATIC, CH_TWEAKS);

    /** 动态解析 PLAY 阶段 CustomPayload 的包 ID，兼容 1.21.11 ~ 26.4 */
    private static final int S2C_ID = resolvePacketId(true);
    private static final int C2S_ID = resolvePacketId(false);

    /** 记录当前活跃连接检测到的通道模式（供 Litematica 任务回退与重连使用） */
    private static final Map<String, ServuxConvertMode> ACTIVE_MODES = new ConcurrentHashMap<>();
    private static final Map<String, Integer> CLIENT_VERS = new ConcurrentHashMap<>();

    private final Map<String, SplitBuf> inSplits = new HashMap<>();
    private final Map<String, SplitBuf> outSplits = new HashMap<>();

    private static int resolvePacketId(boolean s2c) {
        AtomicInteger id = new AtomicInteger(-1);
        var details = s2c ? GameProtocols.CLIENTBOUND_TEMPLATE.details() : GameProtocols.SERVERBOUND_TEMPLATE.details();
        var target = s2c ? CommonPacketTypes.CLIENTBOUND_CUSTOM_PAYLOAD : CommonPacketTypes.SERVERBOUND_CUSTOM_PAYLOAD;
        details.listPackets((type, pid) -> { if (type.equals(target)) id.set(pid); });
        return id.get();
    }

    public static ServuxConvertMode getConfigMode() {
        return (ServuxConvertMode) Configs.Functions.SERVUX_CONVERT_MODE.getOptionListValue();
    }

    /** 转旧版模式（或自动模式探测出旧版 Servux）时，将投影不支持的创造模式任务转为指令执行 */
    public static boolean shouldFallbackLitematicaTaskToCmd() {
        if (!Configs.Functions.SERVUX_LITEMATICA_TASK_TO_CMD.getBooleanValue()) return false;
        ServuxConvertMode mode = getConfigMode();
        return mode == ServuxConvertMode.TO_LEGACY
                || (mode == ServuxConvertMode.AUTO && ACTIVE_MODES.get(CH_LITEMATIC) == ServuxConvertMode.TO_LEGACY);
    }

    /** 功能页“更新”按钮项：点击后触发投影重连并保持按钮文本不变 */
    public static final IConfigOptionListEntry RECONNECT_ACTION = new IConfigOptionListEntry() {
        @Override public String getStringValue() { return "refresh"; }
        @Override public String getDisplayName() { return StringUtils.translate("asa.gui.button.servuxReconnect"); }
        @Override public IConfigOptionListEntry cycle(boolean forward) { reconnectLitematica(); return this; }
        @Override public IConfigOptionListEntry fromString(String value) { return this; }
    };

    /** 点击“更新”按钮触发：重置探测缓存并让 Litematica 重新尝试连接服务端 Servux */
    public static void reconnectLitematica() {
        Minecraft mc = Minecraft.getInstance();
        if (!FabricLoader.getInstance().isModLoaded("litematica") || mc.level == null || mc.hasSingleplayerServer()) {
            ChatHelper.actionBar(ChatHelper.c("y 仅多人服务器且加载投影时可重连 Servux"));
            return;
        }
        try {
            EntityDataManager mgr = EntityDataManager.getInstance();
            ACTIVE_MODES.remove(CH_LITEMATIC);
            CLIENT_VERS.remove(CH_LITEMATIC);
            mgr.reset(true);       // 清除旧连接状态与失败计数
            mgr.reset(false);      // 恢复当前客户端世界引用与 OP 检查状态
            mgr.onWorldPre();      // 重新注册接收器
            mgr.requestMetadata(); // 立即发送新的 Metadata 握手请求
            ChatHelper.actionBar(ChatHelper.c("g 已令投影重新尝试连接服务端 Servux"));
        } catch (Throwable t) {
            AsaMod.LOGGER.warn("[ASA-Servux] 投影重连失败: {}", t.getMessage());
        }
    }

    public void reset() {
        inSplits.clear();
        outSplits.clear();
        ACTIVE_MODES.clear();
        CLIENT_VERS.clear();
    }

    public static void attach(ChannelPipeline p, boolean inbound, ServuxProtocolCompat inst) {
        if (p == null) return;
        if (inbound && S2C_ID >= 0 && p.get(IN_HANDLER) == null && p.get("decoder") != null) {
            p.addBefore("decoder", IN_HANDLER, new Inbound(inst));
        } else if (!inbound && C2S_ID >= 0 && p.get(OUT_HANDLER) == null && p.get("encoder") != null) {
            p.addBefore("encoder", OUT_HANDLER, new Outbound(inst));
        }
    }

    public static void detach(ChannelPipeline p, boolean inbound) {
        String name = inbound ? IN_HANDLER : OUT_HANDLER;
        if (p != null && p.get(name) != null) p.remove(name);
    }

    private static int modernVer(String ch) { return (CH_STRUCT.equals(ch) || CH_HUD.equals(ch)) ? 3 : 2; }
    private static int legacyVer(String ch) { return (CH_STRUCT.equals(ch) || CH_HUD.equals(ch)) ? 2 : 1; }

    /** 核心转换入口：仅在 TO_LEGACY（或 AUTO 探测为 TO_LEGACY）时进行新旧互转 */
    private List<byte[]> translate(String ch, byte[] payload, boolean s2c) {
        ServuxConvertMode cfgMode = getConfigMode();
        if (cfgMode == ServuxConvertMode.PASSTHROUGH) return List.of(payload);

        ByteBuf in = Unpooled.wrappedBuffer(payload);
        try {
            if (!in.isReadable()) return List.of(payload);
            int type = VarInt.read(in);

            // AUTO 模式：在握手阶段用 1 次往返自动识别服务端是否旧版 Servux
            if (cfgMode == ServuxConvertMode.AUTO) {
                boolean isReg = CH_STRUCT.equals(ch) ? type == 3 : type == 2;
                if (!s2c && isReg) {
                    CompoundTag tag = readLegacyNbt(in);
                    CLIENT_VERS.put(ch, tag.getIntOr("version", modernVer(ch)));
                    tag.putInt("version", modernVer(ch)); // 新旧服务端均放行新版号
                    return List.of(writeLegacyNbtPacket(type, tag));
                }
                if (s2c && type == 1) {
                    CompoundTag tag = readLegacyNbt(in);
                    int sVer = tag.getIntOr("version", -1);
                    int cVer = CLIENT_VERS.getOrDefault(ch, sVer);
                    ServuxConvertMode resolved = (sVer > 0 && cVer > sVer)
                            ? ServuxConvertMode.TO_LEGACY : ServuxConvertMode.PASSTHROUGH;
                    ACTIVE_MODES.put(ch, resolved);
                    AsaMod.LOGGER.info("[ASA-Servux] 自动探测 {}: client={}, server={} -> {}", ch, cVer, sVer, resolved.getStringValue());
                    if (tag.contains("version") && cVer > 0) tag.putInt("version", cVer);
                    return List.of(writeLegacyNbtPacket(type, tag));
                }
                if (ACTIVE_MODES.getOrDefault(ch, ServuxConvertMode.PASSTHROUGH) != ServuxConvertMode.TO_LEGACY) {
                    return List.of(payload);
                }
            }

            // 此时处于 TO_LEGACY：C2S 为 新->旧，S2C 为 旧->新
            boolean legacyToModern = s2c;
            return switch (ch) {
                case CH_STRUCT -> switch (type) {
                    case 1, 3 -> List.of(rewriteVer(type, in, legacyToModern ? modernVer(ch) : legacyVer(ch)));
                    case 2 -> translateSplit(ch, type, in, s2c, legacyToModern, false);
                    case 4 -> List.of(payload);
                    default -> dropUnsupported(ch, type, s2c);
                };
                case CH_HUD -> switch (type) {
                    case 1, 2 -> List.of(rewriteVer(type, in, legacyToModern ? modernVer(ch) : legacyVer(ch)));
                    case 3, 4, 5, 6, 7, 8 -> List.of(convertNbt(type, in, legacyToModern, 0));
                    case 11 -> translateSplit(ch, type, in, s2c, legacyToModern, false);
                    default -> dropUnsupported(ch, type, s2c); // 含新版 9 号注销回复包
                };
                case CH_ENTITY, CH_TWEAKS, CH_LITEMATIC -> switch (type) {
                    case 1, 2 -> List.of(rewriteVer(type, in, legacyToModern ? modernVer(ch) : legacyVer(ch)));
                    case 3 -> List.of(prependZeroVarIntAndCopy(type, in, 8)); // C2S BlockEntityRequest 补旧版 txId
                    case 4 -> List.of(prependZeroVarIntAndCopy(type, in, -1)); // C2S EntityRequest 补旧版 txId
                    case 5 -> List.of(convertNbt(type, in, legacyToModern, 1)); // long pos + NBT
                    case 6 -> List.of(convertNbt(type, in, legacyToModern, 2)); // VarInt id + NBT
                    case 7 -> CH_LITEMATIC.equals(ch)
                            ? List.of(convertNbt(type, in, legacyToModern, 1)) // Litematica 区块批量 NBT 请求
                            : dropUnsupported(ch, type, s2c);                  // entity/tweaks 新版注销包
                    case 11 -> translateSplit(ch, type, in, s2c, legacyToModern, false);
                    case 13 -> translateSplit(ch, type, in, s2c, legacyToModern, true); // C2S 分片补旧版 subType
                    default -> dropUnsupported(ch, type, s2c); // 含 Litematica 新版 8/14/15/16/17 号包
                };
                default -> List.of(payload);
            };
        } catch (Exception e) {
            AsaMod.LOGGER.warn("[ASA-Servux] 转换异常 ({}, {}): {}", ch, s2c ? "S2C" : "C2S", e.getMessage());
            return List.of();
        } finally {
            in.release();
        }
    }

    private List<byte[]> dropUnsupported(String ch, int type, boolean s2c) {
        AsaMod.LOGGER.warn("[ASA-Servux] 旧版协议不支持该数据包，已丢弃: channel={}, dir={}, type={}", ch, s2c ? "S2C" : "C2S", type);
        return List.of();
    }

    // ==================== NBT / DataTag / 分片编解码辅助 ====================

    private static CompoundTag readLegacyNbt(ByteBuf buf) {
        Tag tag = FriendlyByteBuf.readNbt(buf, NbtAccounter.unlimitedHeap());
        return tag instanceof CompoundTag c ? c : new CompoundTag();
    }

    private static CompoundTag readModernDataTag(ByteBuf buf) throws IOException {
        int len = buf.readInt();
        if (len <= 0) return new CompoundTag();
        byte[] bytes = new byte[len];
        buf.readBytes(bytes);
        try {
            return NbtIo.readCompressed(new ByteArrayInputStream(bytes), NbtAccounter.unlimitedHeap());
        } catch (ZipException ignored) {
            try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(bytes))) {
                return NbtIo.read(dis, NbtAccounter.unlimitedHeap());
            }
        }
    }

    private static void writeModernDataTag(ByteBuf buf, CompoundTag tag) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        NbtIo.writeCompressed(tag != null ? tag : new CompoundTag(), baos);
        byte[] data = baos.toByteArray();
        buf.writeInt(data.length);
        buf.writeBytes(data);
    }

    private static byte[] writeLegacyNbtPacket(int type, CompoundTag tag) {
        ByteBuf out = Unpooled.buffer();
        try { VarInt.write(out, type); FriendlyByteBuf.writeNbt(out, tag); return toBytes(out); }
        finally { out.release(); }
    }

    private static byte[] rewriteVer(int type, ByteBuf in, int ver) {
        CompoundTag tag = readLegacyNbt(in);
        if (tag.contains("version")) tag.putInt("version", ver);
        return writeLegacyNbtPacket(type, tag);
    }

    /** prefixMode: 0=无前缀, 1=long(BlockPos/ChunkPos), 2=VarInt(entityId) */
    private static byte[] convertNbt(int type, ByteBuf in, boolean toModern, int prefixMode) throws IOException {
        ByteBuf out = Unpooled.buffer();
        try {
            VarInt.write(out, type);
            if (prefixMode == 1) out.writeLong(in.readLong());
            else if (prefixMode == 2) VarInt.write(out, VarInt.read(in));
            CompoundTag tag = toModern ? readLegacyNbt(in) : readModernDataTag(in);
            if (toModern) writeModernDataTag(out, tag); else FriendlyByteBuf.writeNbt(out, tag);
            return toBytes(out);
        } finally { out.release(); }
    }

    private static byte[] prependZeroVarIntAndCopy(int type, ByteBuf in, int fixedBytes) {
        ByteBuf out = Unpooled.buffer(16);
        try {
            VarInt.write(out, type);
            VarInt.write(out, 0);
            if (fixedBytes == 8) out.writeLong(in.readLong());
            else VarInt.write(out, VarInt.read(in));
            return toBytes(out);
        } finally { out.release(); }
    }

    /** PacketSplitter 分片重组 -> 转换 -> 重拆（c2sSubType=true 时为旧版 13 号包补 VarInt(0)） */
    private List<byte[]> translateSplit(String ch, int type, ByteBuf slice, boolean s2c, boolean toModern, boolean c2sSubType) throws IOException {
        Map<String, SplitBuf> map = s2c ? inSplits : outSplits;
        String key = ch + "#" + type;
        SplitBuf sb = map.computeIfAbsent(key, k -> new SplitBuf(VarInt.read(slice)));
        sb.append(slice);
        if (!sb.done()) return List.of();
        map.remove(key);

        ByteBuf fullIn = Unpooled.wrappedBuffer(sb.bytes());
        ByteBuf fullOut = Unpooled.buffer();
        try {
            CompoundTag tag = toModern ? readLegacyNbt(fullIn) : readModernDataTag(fullIn);
            if (c2sSubType && !toModern) VarInt.write(fullOut, 0);
            if (toModern) writeModernDataTag(fullOut, tag); else FriendlyByteBuf.writeNbt(fullOut, tag);
            return split(type, toBytes(fullOut), s2c);
        } finally { fullIn.release(); fullOut.release(); }
    }

    private static List<byte[]> split(int type, byte[] data, boolean s2c) {
        int max = (s2c ? 1048576 : 32767) - 5;
        List<byte[]> list = new ArrayList<>();
        int off = 0;
        boolean first = true;
        do {
            int hdr = VarInt.getByteSize(type) + (first ? VarInt.getByteSize(data.length) : 0);
            int len = Math.min(data.length - off, Math.max(1, max - hdr));
            ByteBuf b = Unpooled.buffer(hdr + len);
            try {
                VarInt.write(b, type);
                if (first) { VarInt.write(b, data.length); first = false; }
                b.writeBytes(data, off, len);
                list.add(toBytes(b));
            } finally { b.release(); }
            off += len;
        } while (off < data.length);
        return list;
    }

    private static ByteBuf frame(ChannelHandlerContext ctx, int pid, String ch, byte[] body) {
        ByteBuf out = ctx.alloc().buffer(16 + ch.length() + body.length);
        VarInt.write(out, pid);
        new FriendlyByteBuf(out).writeUtf(ch);
        out.writeBytes(body);
        return out;
    }

    private static byte[] toBytes(ByteBuf b) {
        byte[] out = new byte[b.readableBytes()];
        b.readBytes(out);
        return out;
    }

    private static final class SplitBuf {
        final int expected;
        final ByteArrayOutputStream out;
        SplitBuf(int expected) { this.expected = Math.max(0, expected); this.out = new ByteArrayOutputStream(Math.min(this.expected, 65536)); }
        void append(ByteBuf s) {
            int n = Math.min(s.readableBytes(), Math.max(0, expected - out.size()));
            if (n > 0) { byte[] tmp = new byte[n]; s.readBytes(tmp); out.write(tmp, 0, n); }
        }
        boolean done() { return out.size() >= expected; }
        byte[] bytes() { return out.toByteArray(); }
    }

    private record Payload(String channel, byte[] body) {}

    private static Payload readPayload(ByteBuf source, int packetId) {
        ByteBuf view = source.duplicate();
        try {
            if (VarInt.read(view) != packetId) return null;
            String channel = new FriendlyByteBuf(view).readUtf(32767);
            return CHANNELS.contains(channel) ? new Payload(channel, toBytes(view)) : null;
        } catch (RuntimeException ignored) {
            // 解析失败时透传，原包的读取位置和引用计数均未改变。
            return null;
        }
    }

    private static final class Inbound extends ChannelInboundHandlerAdapter {
        private final ServuxProtocolCompat inst;
        Inbound(ServuxProtocolCompat inst) { this.inst = inst; }

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            if (!(msg instanceof ByteBuf buf) || getConfigMode() == ServuxConvertMode.PASSTHROUGH || !buf.isReadable()) {
                ctx.fireChannelRead(msg);
                return;
            }
            Payload packet = readPayload(buf, S2C_ID);
            if (packet == null) {
                ctx.fireChannelRead(msg);
                return;
            }
            buf.release();
            for (byte[] out : inst.translate(packet.channel(), packet.body(), true)) ctx.fireChannelRead(frame(ctx, S2C_ID, packet.channel(), out));
        }

        @Override public void channelInactive(ChannelHandlerContext ctx) throws Exception { inst.reset(); super.channelInactive(ctx); }
    }

    private static final class Outbound extends ChannelOutboundHandlerAdapter {
        private final ServuxProtocolCompat inst;
        Outbound(ServuxProtocolCompat inst) { this.inst = inst; }

        @Override
        public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
            if (!(msg instanceof ByteBuf buf) || getConfigMode() == ServuxConvertMode.PASSTHROUGH || !buf.isReadable()) {
                ctx.write(msg, promise);
                return;
            }
            Payload packet = readPayload(buf, C2S_ID);
            if (packet == null) {
                ctx.write(msg, promise);
                return;
            }
            buf.release();
            List<byte[]> outs = inst.translate(packet.channel(), packet.body(), false);
            if (outs.isEmpty()) { promise.trySuccess(); return; }
            for (int i = 0; i < outs.size(); i++) {
                ctx.write(frame(ctx, C2S_ID, packet.channel(), outs.get(i)), i == outs.size() - 1 ? promise : ctx.voidPromise());
            }
        }
    }
}
//?} else {
/*public final class ServuxProtocolCompat {
    public static boolean shouldFallbackLitematicaTaskToCmd() { return false; }
    public static void reconnectLitematica() {}
}
*///?}
