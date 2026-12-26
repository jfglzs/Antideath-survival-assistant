package io.github.jfglzs.asa.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.*;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;

import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.CompletableFuture;

public class PlayerManipulateCommand {
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        var command = CommandUtils.literal("pm")
                                  .requires(source -> Configs.Commands.PLAYER_MANIPULATE_COMMAND.getBooleanValue())
                                  .then(CommandUtils.argument("prefix", StringArgumentType.word())
                                                    .suggests(PlayerManipulateCommand::getPrefixSuggestions)
                                                    .then(makeCommand(true))).then(makeCommand(false))
                                  .then(CommandUtils.argument("mode", StringArgumentType.word()).suggests(PlayerManipulateCommand::getModeSuggestions)
                                                            .then(CommandUtils.argument("action", StringArgumentType.greedyString())
                                                                              .suggests(PlayerManipulateCommand::getActionSuggestions)
                                                                              .executes(PlayerManipulateCommand::processRangeMode)));
        dispatcher.register(command);
    }

    private static ArgumentBuilder<FabricClientCommandSource, ?> makeCommand(boolean enablePrefix) {
        return CommandUtils.argument("start", IntegerArgumentType.integer(1))
                           .then(CommandUtils.argument("end", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                             .then(CommandUtils.argument("action", StringArgumentType.greedyString())
                                                               .suggests(PlayerManipulateCommand::getActionSuggestions)
                                                               .executes(source -> process(source, enablePrefix))));
    }

    private static int processRangeMode(CommandContext<FabricClientCommandSource> source) {
        var action = StringArgumentType.getString(source, "action");
        var mode = StringArgumentType.getString(source, "mode");
        double dh = Configs.Commands.PLAYER_MANIPULATE_BY_RANGE.getDoubleValue();
        var prefix = Configs.Commands.PLAYER_MANIPULATE_COMMAND_DEFAULT_PREFIX.getStringValue();
        ClientLevel level = MCUtils.getLevel();
        LocalPlayer player = MCUtils.getLocalPlayer();

        HashSet<String> set = new HashSet<>();
        level.players().stream().filter(p -> p.distanceTo(player) <= dh && p != player)
             .forEach(p1 -> {
                 String name = PlayerUtils.getName(p1);
                 if (mode.equals("byRange_Ping")) {
                     PlayerInfo info = PlayerUtils.getPlayerInfo(name);
                     if (info == null || info.getLatency() == 0)
                               set.add(name);
                 }
                 else if (mode.equals("byRange_Prefix") && name.startsWith(prefix))
                    set.add(name);
             });

        ThreadUtils.runAsync(() -> startWithAction(set, action));
        return Command.SINGLE_SUCCESS;
    }


    private static int process(CommandContext<FabricClientCommandSource> source, boolean enablePrefix) {
        var prefix = enablePrefix ? StringArgumentType.getString(source, "prefix") : Configs.Commands.PLAYER_MANIPULATE_COMMAND_DEFAULT_PREFIX.getStringValue();
        var start = IntegerArgumentType.getInteger(source, "start");
        var end = IntegerArgumentType.getInteger(source, "end");
        var action = StringArgumentType.getString(source, "action");
        ThreadUtils.runAsync(() -> {
            HashSet<String> set = new HashSet<>();
            for (int i = start; i <= end; i++) {
                String playerName = prefix + i;
                set.add(playerName);
            }
            startWithAction(set, action);
        });
        return Command.SINGLE_SUCCESS;
    }

    private static void startWithAction(Collection<String> playerNames, String action) {
        int cur = 0;
        int size = playerNames.size();

        for (String playerName : playerNames) {
            try {
                Thread.sleep(Configs.Commands.PLAYER_MANIPULATE_COMMAND_WAIT_TIME.getIntegerValue());
                double progress = (double) (size - cur++) / size;
                ChatHelper.actionBar(ProgressBar.getProgress(progress));
                MCUtils.executeTask(() -> MCUtils.executeCommand("player %s %s".formatted(playerName, action)));
            }
            catch (Exception e) {
                AsaMod.LOGGER.error("cant execute player action: {}", action, e);
                return;
            }
        }
    }

    private static CompletableFuture<Suggestions> getPrefixSuggestions(CommandContext<FabricClientCommandSource> sp,
                                                                       SuggestionsBuilder c) {
        c.suggest("bot_");
        return c.buildFuture();
    }

    private static CompletableFuture<Suggestions> getModeSuggestions(CommandContext<FabricClientCommandSource> sp,
                                                                     SuggestionsBuilder c) {
        c.suggest("byRange_Ping");
        c.suggest("byRange_Prefix");
        return c.buildFuture();
    }

    private static CompletableFuture<Suggestions> getActionSuggestions(CommandContext<FabricClientCommandSource> sp,
                                                                       SuggestionsBuilder c) {
        c.suggest("spawn");
        c.suggest("kill");
        c.suggest("rejoin");
        c.suggest("use");
        c.suggest("dropStack all");
        c.suggest("attack interval 10");
        c.suggest("attack");
        c.suggest("look");
        c.suggest("use perTick 64");
        c.suggest("use continuous");
        c.suggest("move forward");
        return c.buildFuture();
    }
}

