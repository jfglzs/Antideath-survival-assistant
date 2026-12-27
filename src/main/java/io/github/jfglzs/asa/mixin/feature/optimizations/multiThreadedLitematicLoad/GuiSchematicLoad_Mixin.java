package io.github.jfglzs.asa.mixin.feature.optimizations.multiThreadedLitematicLoad;

//? if >1.21.4 {

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.litematica.gui.GuiSchematicLoad;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.AsyncLoadContext;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.github.jfglzs.asa.utils.MCUtils;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Mixin(targets = "fi.dy.masa.litematica.gui.GuiSchematicLoad$ButtonListener")
public abstract class GuiSchematicLoad_Mixin {
    @Unique private static volatile CompletableFuture<LitematicaSchematic> asa$future;
    @Unique private static boolean isLoading;
    @Unique private static LitematicaSchematic cachedSchematic;
    @Unique private static WidgetFileBrowserBase.DirectoryEntry cachedEntry;
    @Final
    @Shadow
    private GuiSchematicLoad gui;

    @Shadow
    //? if <26.4 {
    public abstract void actionPerformedWithButton(ButtonBase button, int mouseButton);
    //?} else {
    /*public abstract boolean handleAction(ButtonBase button, int mouseButton);
     *///?}

    //~ if >=26.4 'actionPerformedWithButton' -> 'handleAction' {
    @WrapOperation(
            method = "actionPerformedWithButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lfi/dy/masa/litematica/schematic/LitematicaSchematic;createFromFile(Ljava/nio/file/Path;Ljava/lang/String;)Lfi/dy/masa/litematica/schematic/LitematicaSchematic;"
            )
    )
    private static LitematicaSchematic createFromFile(java.nio.file.Path dir, String fileName,
                                                      Operation<LitematicaSchematic> original) {
        if (! Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue())
            return original.call(dir, fileName);
        return cachedSchematic;
    }

    @Inject(
            method = "actionPerformedWithButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lfi/dy/masa/litematica/schematic/LitematicaSchematic;createFromFile(Ljava/nio/file/Path;Ljava/lang/String;)Lfi/dy/masa/litematica/schematic/LitematicaSchematic;"
            ),
            cancellable = true
    )
            //~ if >=26.4 'CallbackInfo' -> 'CallbackInfoReturnable<?>' {
    private void actionPerformedWithButton(ButtonBase button, int mouseButton,
                                           org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci,
                                           @Local WidgetFileBrowserBase.DirectoryEntry entry) {
        //~}
        if (! Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() || button == null)
            return;

        //~ if >1.21.11 '.getName()' -> '.name()' {
        this.runTask(() -> LitematicaSchematic.createFromFile(entry.getDirectory(), entry.name()));
        //~}
        ci.cancel();
    }

    @ModifyVariable(
            method = "actionPerformedWithButton",
            at = @At(
                    value = "STORE",
                    ordinal = 0
            ),
            name = "entry"
    )
    public WidgetFileBrowserBase.DirectoryEntry actionPerformedWithButton(WidgetFileBrowserBase.DirectoryEntry entry) {
        if (! isLoading) {
            cachedEntry = entry;
        }
        
        return cachedEntry;
    }

    @Unique
    private void runTask(Supplier<LitematicaSchematic> task) {
        if (asa$future == null || asa$future.isDone()) {
            this.gui.addMessage(Message.MessageType.INFO, "asa.asyncLitematicaLoad.start", Configs.Optimizations.ASYNC_LITEMATICA_LOAD_THREAD_AMOUNT.getIntegerValue());
            asa$future = CompletableFuture.supplyAsync(() -> {
                AsyncLoadContext.begin();
                try {
                    return task.get();
                }
                finally {
                    AsyncLoadContext.end();
                }
            });
            asa$future.whenComplete((schematic, e) -> {
                if (e != null || schematic == null) {
                    MCUtils.executeTask(() -> {
                        String errMsg = e != null ? e.getMessage() : "No Exception";
                        this.gui.addMessage(Message.MessageType.ERROR, "asa.asyncLitematicaLoad.err", errMsg);
                        ChatHelper.actionBar(Component.translatable("asa.asyncLitematicaLoad.err", errMsg));
                    });
                    AsaMod.LOGGER.error("Error when load async", e);
                }
                else {
                    MCUtils.executeTask(() -> {
                        ChatHelper.actionBar(Component.translatable("asa.asyncLitematicaLoad.complete"));
                        isLoading = true;
                        cachedSchematic = schematic;
                        this.actionPerformedWithButton(null, 0);
                        isLoading = false;
                    });
                }
            });
        }
        else {
            this.gui.addMessage(Message.MessageType.WARNING, "asa.asyncLitematicaLoad.working");
        }
    }
    //~}
}
//?} else {
/*@org.spongepowered.asm.mixin.Mixin(io.github.jfglzs.asa.utils.DummyClass.class)
public class GuiSchematicLoad_Mixin {}
*///?}



