package io.github.jfglzs.asa.utils;

import io.github.jfglzs.asa.AsaMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

//~ if <1.21.11 'Identifier' -> 'ResourceLocation' {
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
//~}

public class MCUtils {
    private static final Minecraft MC = Minecraft.getInstance();
    private static int tickCount = 0;

    public static int getTickCount() {
        return tickCount;
    }

    public static void tick() {
        tickCount++;
    }

    public static Minecraft getMinecraft() {
        return MC;
    }

    public static LocalPlayer getLocalPlayer() {
        return MC.player;
    }

    public static ClientLevel getLevel() {
        return MC.level;
    }

    public static void executeCommand(String command) {
        AsaMod.debugMessage(() -> "Executing command: " + command);
        if (MC.player != null && command != null) {
            MC.player.connection.sendCommand(command.replaceFirst("/", ""));
        }
    }

    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static String getItemID(Item item) {
        var id = BuiltInRegistries.ITEM.getKey(item);
        return id.toString();
    }

    public static String getBlockID(Block block) {
        var id = BuiltInRegistries.BLOCK.getKey(block);
        return id.toString();
    }

    public static Block getBlock(String blockID) {
        String id = blockID;
        if (id.contains("minecraft"))
            id = id.replace("minecraft:", "");
        //? if >=1.21.11 {
        var identifier = Identifier.withDefaultNamespace(id);
        //?} else {
        /*var identifier = ResourceLocation.withDefaultNamespace(id);
         *///?}
        //~ if <=1.21.1 '.getValue(' -> '.get(' {
        return BuiltInRegistries.BLOCK.getValue(identifier);
        //~}
    }

    public static Item getItem(String blockID) {
        String id = blockID;
        if (id.contains("minecraft"))
            id = id.replace("minecraft:", "");
        //? if >=1.21.11 {
        var identifier = Identifier.withDefaultNamespace(id);
        //?} else {
        /*var identifier = ResourceLocation.withDefaultNamespace(id);
         *///?}
        //~ if <=1.21.1 '.getValue(' -> '.get(' {
        return BuiltInRegistries.ITEM.getValue(identifier);
        //~}
    }

    public static Screen getScreen() {
        //~ if >=26.2 '.screen' -> '.gui.screen()' {
        return MC.gui.screen();
        //~}
    }

    public static void setScreen(Screen screen) {
        //~ if >=26.2 'setScreen' -> 'setScreenAndShow' {
        MC.setScreenAndShow(screen);
        //~}
    }

    public static boolean isPlayerOnline(String playerName) {
        ClientLevel level = MCUtils.getLevel();
        if (level == null)
            return false;

        for (AbstractClientPlayer player : level.players()) {
            if (PlayerUtils.getName(player).equalsIgnoreCase(playerName))
                return true;
        }
        return false;
    }

    public static void disconnect() {
        ClientLevel level = MCUtils.getLevel();
        if (level == null)
            return;
        //? if <1.21.8 {
        /*level.disconnect();
         *///?} else if <1.21.10 {
        /*level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
         *///?} else {
        MCUtils.getMinecraft().disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        //?}
    }

    public static ClientPacketListener getConnection() {
        return MCUtils.getMinecraft().getConnection();
    }

    public static void executeTask(Runnable toRun) {
        MC.submit(toRun);
    }

    public static long pack(int x, int y, int z) {
        long lx = x & 0x7FFFFFFL;        // 27 bit
        long ly = (y + 64) & 0x1FFL;     // 9 bit (-64 - 320)
        long lz = z & 0x7FFFFFFL;        // 27 bit

        return lx | (ly << 27) | (lz << 36);
    }

    public static boolean isContainerEmpty(NonNullList<ItemStack> items) {
        for (ItemStack item : items) {
            if (! item.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static SignText getText(SignBlockEntity sbe, boolean isFront) {
        //? if <26.3 {
        return sbe.getText(isFront);
        //?} else {
        // return isFront ? sbe.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT) : sbe.getText(net.minecraft.world.level.block.entity.SignTextSlot.BACK);
        //?}
    }

    public static SignText getTextByPlayerFacing(SignBlockEntity sbe, Player player) {
        return MCUtils.getText(sbe, MCUtils.getPlayerSignFacing(sbe, player));
    }

    private static boolean getPlayerSignFacing(SignBlockEntity sbe, Player player) {
        //? if <26.3 {
        return sbe.isFacingFrontText(player);
        //?} else {
        //return sbe.getSlotPlayerIsFacing(player) == net.minecraft.world.level.block.entity.SignTextSlot.FRONT;
        //?}
    }
}
