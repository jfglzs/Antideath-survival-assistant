package io.github.jfglzs.asa.feature.fakePlayerKillAura;

import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.PlayerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FakePlayerKillAura {
    public static void kill() {
        Minecraft mc = MCUtils.getMinecraft();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;

        if (level == null || player == null)
            return;

        double dh = Configs.Functions.FAKE_PLAYER_KILL_AURA_RANGE.getDoubleValue();

        Set<AbstractClientPlayer> filteredPlayers = level.players()
                                                         .stream()
                                                         .filter(p -> p.distanceTo(player) <= dh && p instanceof RemotePlayer)
                                                         .collect(Collectors.toCollection(HashSet::new));
        //兼容ROF 假人列表合并
        var filteredPlayers1 = level.getEntitiesOfClass(AbstractClientPlayer.class, player.getBoundingBox().inflate(dh), p1 -> p1 instanceof RemotePlayer);

        filteredPlayers.addAll(filteredPlayers1);
        filteredPlayers.forEach(FakePlayerKillAura::kill);
    }

    private static void kill(Player player) {
        String name = PlayerUtils.getName(player);
        var info = PlayerUtils.getPlayerInfo(name);
        if (info != null && info.getLatency() == 0 && isInList(name))
            MCUtils.executeCommand("player %s kill".formatted(name));
    }

    private static boolean isInList(String name) {
        if (Configs.Functions.ENABLE_FAKE_PLAYER_KILL_AURA_WHITELIST.getBooleanValue()) {
            return Configs.isInList(name, Configs.Lists.FAKE_PLAYER_KILL_AURA_WHITELIST.getStrings());
        }
        else if (Configs.Functions.ENABLE_FAKE_PLAYER_KILL_AURA_BLACKLIST.getBooleanValue()) {
            return ! Configs.isInList(name, Configs.Lists.FAKE_PLAYER_KILL_AURA_BLACKLIST.getStrings());
        }
        return true;
    }
}
