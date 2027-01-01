package io.github.jfglzs.asa.mixin.feature.optimizations.multiThreadedLitematicLoad;

//? if >1.21.4 {

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.dy.masa.litematica.gui.GuiSchematicLoad;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.malilib.gui.Message;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.AsyncLoadContext;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.github.jfglzs.asa.utils.MCUtils;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;

@Mixin(targets = "fi.dy.masa.litematica.gui.GuiSchematicLoad$ButtonListener")
public abstract class GuiSchematicLoadAsync_Mixin {
    @Shadow
    @Final
    private GuiSchematicLoad gui;

    @WrapOperation(
            method = "schematicLoadPreAction",
            at = @At(
                    value = "INVOKE",
                    target = "Lfi/dy/masa/litematica/schematic/LitematicaSchematic;createFromFile(Ljava/nio/file/Path;Ljava/lang/String;)Lfi/dy/masa/litematica/schematic/LitematicaSchematic;"
            ),
            require = 0
    )
    private LitematicaSchematic asa$trackNativePreload(Path dir, String fileName, Operation<LitematicaSchematic> original) {
        if (!Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue()) {
            return original.call(dir, fileName);
        }

        AsyncLoadContext.begin();
        try {
            LitematicaSchematic schematic = original.call(dir, fileName);
            if (schematic == null) {
                asa$reportError(fileName, null);
            }
            return schematic;
        }
        catch (RuntimeException | Error e) {
            asa$reportError(fileName, e);
            throw e;
        }
        finally {
            AsyncLoadContext.end();
        }
    }

    @Inject(
            method = "schematicLoadPostAction",
            at = @At("RETURN"),
            require = 0
    )
    private void asa$onNativePostActionReturn(CallbackInfoReturnable<Boolean> cir) {
        if (Configs.Optimizations.ASYNC_LITEMATICA_LOAD.getBooleanValue()) {
            MCUtils.executeTask(() -> ChatHelper.actionBar(Component.translatable("asa.asyncLitematicaLoad.complete")));
        }
    }

    @Unique
    private void asa$reportError(String fileName, Throwable error) {
        String detail = error != null && error.getMessage() != null ? error.getMessage() : fileName;
        MCUtils.executeTask(() -> {
            this.gui.addMessage(Message.MessageType.ERROR, "asa.asyncLitematicaLoad.err", detail);
            ChatHelper.actionBar(Component.translatable("asa.asyncLitematicaLoad.err", detail));
        });
        AsaMod.LOGGER.error("Error when load async: {}", fileName, error);
    }
}
//?} else {
/*@org.spongepowered.asm.mixin.Mixin(io.github.jfglzs.asa.utils.DummyClass.class)
public class GuiSchematicLoadAsync_Mixin {}
*///?}
