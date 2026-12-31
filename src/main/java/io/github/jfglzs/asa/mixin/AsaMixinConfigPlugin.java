package io.github.jfglzs.asa.mixin;

import io.github.jfglzs.asa.utils.LitematicaLoadCompat;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class AsaMixinConfigPlugin implements IMixinConfigPlugin {
    private static final String BUTTON_LISTENER = "fi.dy.masa.litematica.gui.GuiSchematicLoad$ButtonListener";
    private static final String ASYNC_PACKAGE = "io.github.jfglzs.asa.mixin.feature.optimizations.multiThreadedLitematicLoad.";
    private static final Set<String> LITEMATICA_MIXINS = Set.of(
            ASYNC_PACKAGE + "DataManager_Mixin",
            ASYNC_PACKAGE + "LitematicaSchematic_Mixin",
            ASYNC_PACKAGE + "OverlayRenderer_Mixin",
            ASYNC_PACKAGE + "GuiSchematicLoad_Mixin",
            ASYNC_PACKAGE + "GuiSchematicLoadAsync_Mixin",
            "io.github.jfglzs.asa.mixin.feature.disables.disableSubtitle.MaterialListHudRenderer_Mixin",
            "io.github.jfglzs.asa.mixin.feature.functions.customLitematicaBlockReplace.WorldUtils_Mixin",
            "io.github.jfglzs.asa.mixin.feature.functions.servuxCompat.ToolUtils_Mixin"
    );

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!LITEMATICA_MIXINS.contains(mixinClassName)) {
            return true;
        }
        if (!FabricLoader.getInstance().isModLoaded("litematica")) {
            return false;
        }
        if (mixinClassName.equals(ASYNC_PACKAGE + "GuiSchematicLoad_Mixin")) {
            return targetClassName.equals(BUTTON_LISTENER) && LitematicaLoadCompat.isLegacyLoad();
        }
        if (mixinClassName.equals(ASYNC_PACKAGE + "GuiSchematicLoadAsync_Mixin")) {
            return targetClassName.equals(BUTTON_LISTENER) && LitematicaLoadCompat.isNativeAsyncLoad();
        }
        return targetClassName.startsWith("fi.dy.masa.litematica.");
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
