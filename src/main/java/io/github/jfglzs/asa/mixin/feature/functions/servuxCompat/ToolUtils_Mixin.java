package io.github.jfglzs.asa.mixin.feature.functions.servuxCompat;

//? if >=1.21.11 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.dy.masa.litematica.data.EntityDataManager;
import fi.dy.masa.litematica.util.ToolUtils;
import io.github.jfglzs.asa.feature.servuxCompat.ServuxProtocolCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 当处于 Servux 转旧版模式时，拦截 Litematica 创造模式填充/替换与删除选区里的
 * hasServuxServer() 判断并返回 false，使投影自动回退为原版 /fill 指令任务执行。
 */
@Mixin(value = ToolUtils.class, remap = false)
public class ToolUtils_Mixin {
    @WrapOperation(
            method = {
                    "fillSelectionWithBlock",
                    "deleteSelectionVolumes(Lfi/dy/masa/litematica/selection/AreaSelection;ZLfi/dy/masa/malilib/interfaces/ICompletionListener;Lnet/minecraft/client/Minecraft;)V"
            },
            at = @At(value = "INVOKE", target = "Lfi/dy/masa/litematica/data/EntityDataManager;hasServuxServer()Z"),
            require = 0
    )
    private static boolean asa$fallbackUnsupportedTasksToCommands(EntityDataManager instance, Operation<Boolean> original) {
        if (ServuxProtocolCompat.shouldFallbackLitematicaTaskToCmd()) {
            return false;
        }
        return original.call(instance);
    }
}
//?} else {
/*import io.github.jfglzs.asa.utils.DummyClass;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DummyClass.class)
public class ToolUtils_Mixin {}
*///?}
