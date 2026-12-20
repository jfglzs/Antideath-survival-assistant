package io.github.jfglzs.asa.utils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;

public class CommandUtils {
    public static boolean canUseCommand(String command) {
        var handler = Minecraft.getInstance().getConnection();

        if (handler == null)
            return false;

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
        return root.getRoot().getChild(command) != null;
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



