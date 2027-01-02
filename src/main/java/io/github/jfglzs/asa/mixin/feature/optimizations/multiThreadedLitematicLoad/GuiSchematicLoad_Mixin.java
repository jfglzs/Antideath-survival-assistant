package io.github.jfglzs.asa.mixin.feature.optimizations.multiThreadedLitematicLoad;

//? if >1.21.4 {

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.litematica.gui.GuiSchematicLoad;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.AsyncLoadContext;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.ThreadUtils;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Mixin(targets = "fi.dy.masa.litematica.gui.GuiSchematicLoad$ButtonListener")
public abstract class GuiSchematicLoad_Mixin {
    @Shadow
    @Final
    private GuiSchematicLoad gui;

    @Unique
    private CompletableFuture<LitematicaSchematic> asa$future;
    @Unique
    private LitematicaSchematic asa$preloadedSchematic;
    @Unique
    private DirectoryEntry asa$preloadedEntry;
    @Unique
    private boolean asa$replaying;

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
            ),
            require = 0
    )
    private LitematicaSchematic createFromFile(Path dir, String fileName,
                                               Operation<LitematicaSchematic> original) {
        if (this.asa$replaying) {
            return this.asa$preloadedSchematic;
        }
        return original.call(dir, fileName);
    }

    // Native async builds call createFromFile in schematicLoadPreAction (GuiSchematicLoadAsync_Mixin).
    @Inject(
            method = "actionPerformedWithButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lfi/dy/masa/litematica/schematic/LitematicaSchematic;createFromFile(Ljava/nio/file/Path;Ljava/lang/String;)Lfi/dy/masa/litematica/schematic/LitematicaSchematic;"
            ),
            cancellable = true,
            require = 0
    )
            //~ if >=26.4 'CallbackInfo' -> 'CallbackInfoReturnable<?>' {
    private void actionPerformedWithButton(ButtonBase button, int mouseButton,
                                           org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci,
                                           @Local DirectoryEntry entry) {
        //~}
        if (!Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue() || this.asa$replaying) {
            return;
        }

        ci.cancel();
        this.runTask(entry, button, mouseButton);
    }

    @ModifyVariable(
            method = "actionPerformedWithButton",
            at = @At(
                    value = "STORE",
                    ordinal = 0
            )
    )
    public DirectoryEntry actionPerformedWithButton(DirectoryEntry entry) {
        return this.asa$replaying ? this.asa$preloadedEntry : entry;
    }

    @Unique
    private void runTask(DirectoryEntry entry, ButtonBase button, int mouseButton) {
        if (this.asa$future == null || this.asa$future.isDone()) {
            this.gui.addMessage(Message.MessageType.INFO, "asa.asyncLitematicaLoad.start", Configs.Optimizations.ASYNC_LITEMATICA_LOAD_THREAD_AMOUNT.getIntegerValue());
            this.asa$future = CompletableFuture.supplyAsync(() -> {
                AsyncLoadContext.begin();
                try {
                    //~ if >1.21.11 '.getName()' -> '.name()' {
                    return LitematicaSchematic.createFromFile(entry.getDirectory(), entry.name());
                    //~}
                }
                finally {
                    AsyncLoadContext.end();
                }
            }, ThreadUtils.THREAD_POOL);
            this.asa$future.whenComplete((schematic, e) -> MCUtils.executeTask(() -> {
                Throwable error = e instanceof CompletionException && e.getCause() != null ? e.getCause() : e;
                if (error != null || schematic == null) {
                    String errMsg = error != null && error.getMessage() != null ? error.getMessage() : "null schematic";
                    this.gui.addMessage(Message.MessageType.ERROR, "asa.asyncLitematicaLoad.err", errMsg);
                    ChatHelper.actionBar(Component.translatable("asa.asyncLitematicaLoad.err", errMsg));
                    AsaMod.LOGGER.error("Error when load async", error);
                }
                else {
                    this.asa$preloadedSchematic = schematic;
                    this.asa$preloadedEntry = entry;
                    this.asa$replaying = true;
                    try {
                        this.actionPerformedWithButton(button, mouseButton);
                        ChatHelper.actionBar(Component.translatable("asa.asyncLitematicaLoad.complete"));
                    }
                    finally {
                        this.asa$replaying = false;
                        this.asa$preloadedSchematic = null;
                        this.asa$preloadedEntry = null;
                    }
                }
            }));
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
