package io.github.jfglzs.asa.utils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.CommandNode;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;

import java.util.concurrent.CompletableFuture;

public class CommandUtils {
    public static boolean canUseCommand(String command) {
        return getCommand(command) != null;
    }

    public static CompletableFuture<Suggestions> getSuggestions(String command) {
        var mc = Minecraft.getInstance().getConnection();

        //? if < 26.4 {
        var dispatcher = mc.getCommands();
        var source = mc.getSuggestionsProvider();
        var parse = dispatcher.parse(command, source);

        return dispatcher.getCompletionSuggestions(parse);
        //?} else {
        /*var box = mc.commandSuggestions();
        var source = mc.getSuggestionsProvider();

        return box.parse(command, source).computeSuggestions();
        *///?}
    }

    public static CommandNode<?> getCommand(String command) {
        var handler = Minecraft.getInstance().getConnection();

        if (handler == null)
            return null;

        //? if >=26.4 {
        /*var root = handler.commandSuggestions()
                          .parse("", handler.getSuggestionsProvider())
                          .parseResults()
                          .getContext()
                          .getRootNode();
        *///?} else {
        var root = handler.getCommands();
        //?}
        //~ if >=26.4 '.getRoot().getChild(' -> '.getChild(' {
        return root.getRoot().getChild(command);
        //~}
    }

    //~ if >= 26.1 'ClientCommandManager' -> 'ClientCommands' {
    public static LiteralArgumentBuilder<FabricClientCommandSource> literal(String string) {
        return net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal(string);
    }

    public static RequiredArgumentBuilder<FabricClientCommandSource, ?> argument(String name, ArgumentType<?> type) {
        return net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument(name, type);
    }
    //~}
}



