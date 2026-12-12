package io.github.jfglzs.asa.feature.fakePlayerKillAura;

import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.config.options.FakePlayerKillAuraMode;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.PlayerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

public class FakePlayerKillAura {
    private static final Minecraft MC = MCUtils.getMinecraft();

    public static void kill() {
        Minecraft mc = MCUtils.getMinecraft();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;

        if (level == null || player == null)
            return;

        double dh = Configs.Functions.FAKE_PLAYER_KILL_AURA_RANGE.getDoubleValue();
        level.players().stream().filter(p -> p.distanceTo(player) <= dh).forEach(FakePlayerKillAura::kill);
    }

    private static void kill(Player player) {
        if (player == MC.player)
            return;

        String name = PlayerUtils.getName(player);
        String prefix = Configs.Functions.FAKE_PLAYER_KILL_AURA_PREFIX.getStringValue();

        PlayerInfo info = PlayerUtils.getPlayerInfo(name);

        boolean hasMatchedPing = info != null && info.getLatency() == 0;
        boolean hasMatchedPrefix = prefix == null || name.startsWith(prefix);

        var mode = Configs.Functions.FAKE_PLAYER_KILL_AURA_MODE.getOptionListValue();

        if (mode == FakePlayerKillAuraMode.MIX && ! hasMatchedPing && ! hasMatchedPrefix)
            return;
        if (mode == FakePlayerKillAuraMode.BY_PING && ! hasMatchedPing)
            return;
        if (mode == FakePlayerKillAuraMode.BY_PREFIX && ! hasMatchedPrefix)
            return;
        if (! isInList(name))
            return;

        MCUtils.executeCommand("player %s kill".formatted(name));
    }

    private static boolean isInList(String name) {
        if (Configs.Functions.ENABLE_FAKE_PLAYER_KILL_AURA_WHITELIST.getBooleanValue())
            return Configs.isInList(name, Configs.Lists.FAKE_PLAYER_KILL_AURA_WHITELIST.getStrings());
        else if (Configs.Functions.ENABLE_FAKE_PLAYER_KILL_AURA_BLACKLIST.getBooleanValue())
            return ! Configs.isInList(name, Configs.Lists.FAKE_PLAYER_KILL_AURA_BLACKLIST.getStrings());
        return true;
    }
}
