package io.github.jfglzs.asa.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.*;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class PlayerManipulateCommand {
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        var command = CommandUtils.literal("pm").requires(source -> Configs.Commands.PLAYER_MANIPULATE_COMMAND.getBooleanValue()).then(CommandUtils.argument("prefix", StringArgumentType.word()).suggests(PlayerManipulateCommand::getPrefixSuggestions).then(makeCommand(true))).then(makeCommand(false)).then(CommandUtils.argument("mode", StringArgumentType.word()).suggests(PlayerManipulateCommand::getModeSuggestions).then(CommandUtils.argument("action", StringArgumentType.greedyString()).suggests(PlayerManipulateCommand::getActionSuggestions).executes(PlayerManipulateCommand::processRangeMode)));
        dispatcher.register(command);
    }

    private static ArgumentBuilder<FabricClientCommandSource, ?> makeCommand(boolean enablePrefix) {
        return CommandUtils.argument("start", IntegerArgumentType.integer(1)).then(CommandUtils.argument("end", IntegerArgumentType.integer(0, Integer.MAX_VALUE)).then(CommandUtils.argument("action", StringArgumentType.greedyString()).suggests(PlayerManipulateCommand::getActionSuggestions).executes(source -> process(source, enablePrefix))));
    }

    private static int processRangeMode(CommandContext<FabricClientCommandSource> source) {
        var action = StringArgumentType.getString(source, "action");
        var mode = StringArgumentType.getString(source, "mode");
        double dh = Configs.Commands.PLAYER_MANIPULATE_BY_RANGE.getDoubleValue();
        var prefix = Configs.Commands.PLAYER_MANIPULATE_COMMAND_DEFAULT_PREFIX.getStringValue();
        ClientLevel level = MCUtils.getLevel();
        LocalPlayer player = MCUtils.getLocalPlayer();

        List<String> col = new ArrayList<>();
        level.players().stream().filter(p -> p.distanceTo(player) <= dh && p != player).forEach(p1 -> {
            String name = PlayerUtils.getName(p1);
            if (mode.equals("BY_RANGE_PING") && PlayerUtils.isFakePlayer(name)) {
                col.add(name);
            }
            else if (mode.equals("BY_RANGE_PREFIX") && name.startsWith(prefix))
                col.add(name);
        });

        ThreadUtils.runAsync(() -> startWithAction(col, action));
        return Command.SINGLE_SUCCESS;
    }


    private static int process(CommandContext<FabricClientCommandSource> source, boolean enablePrefix) {
        var prefix = enablePrefix ? StringArgumentType.getString(source, "prefix") : Configs.Commands.PLAYER_MANIPULATE_COMMAND_DEFAULT_PREFIX.getStringValue();
        var start = IntegerArgumentType.getInteger(source, "start");
        var end = IntegerArgumentType.getInteger(source, "end");
        var action = StringArgumentType.getString(source, "action");
        ThreadUtils.runAsync(() -> {
            List<String> col = new ArrayList<>();
            for (int i = start; i <= end; i++) {
                String playerName = prefix + i;
                col.add(playerName);
            }
            startWithAction(col, action);
        });
        return Command.SINGLE_SUCCESS;
    }

    private static void startWithAction(Collection<String> playerNames, String action) {
        AtomicInteger cur = new AtomicInteger();
        int size = playerNames.size();

        for (String playerName : playerNames) {
            try {
                Thread.sleep(Configs.Commands.PLAYER_MANIPULATE_COMMAND_WAIT_TIME.getIntegerValue());
                MCUtils.executeTask(() -> {
                    float progress = (float) cur.incrementAndGet() / size;
                    ChatHelper.actionBar(ProgressBar.getProgress(progress, "[PM] %s -> %s".formatted(playerName, action)));
                    String parsedCommand = parseCommand(playerName, action);
                    MCUtils.executeCommand(parsedCommand);
                });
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
        c.suggest("BY_RANGE_PING");
        c.suggest("BY_RANGE_PREFIX");
        return c.buildFuture();
    }

    private static CompletableFuture<Suggestions> getActionSuggestions(CommandContext<FabricClientCommandSource> sp,
                                                                       SuggestionsBuilder c) {
        String action = StringArgumentType.getString(sp, "action");
        String splittedAction = action.split(" ", 2)[0];
        String parsedCommand = parseCommand("x", action);
        return CommandUtils.getSuggestions(parsedCommand).thenApply(suggestions -> {
            for (Suggestion s : suggestions.getList()) {
                String text = s.getText().replace(" ", "");
                if (action.contains(" "))
                    c.suggest(splittedAction + " " + text);
                else
                    c.suggest(text);
            }
            return c.build();
        });
    }

    private static String parseCommand(String playerName, String action) {
        String prefix = Configs.Commands.PLAYER_MANIPULATE_COMMAND_BASE_CMD.getStringValue();
        return prefix.replace("{player}", playerName).replace("{action}", action);
    }
}

