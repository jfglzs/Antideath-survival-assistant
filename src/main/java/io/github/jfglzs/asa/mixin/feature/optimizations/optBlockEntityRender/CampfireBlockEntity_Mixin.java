package io.github.jfglzs.asa.mixin.feature.optimizations.optBlockEntityRender;

import io.github.jfglzs.asa.accessor.BlockEntityAccessor;
import io.github.jfglzs.asa.utils.MCUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CampfireBlockEntity.class)
public class CampfireBlockEntity_Mixin implements BlockEntityAccessor {
    @Shadow
    @Final
    private NonNullList<ItemStack> items;
    @Unique
    private boolean asa$isEmpty = false;

    @Inject(
            method = "loadAdditional",
            at = @At("TAIL")
    )
    private void shouldSkipRendering(CallbackInfo ci) {
        this.asa$isEmpty = MCUtils.isContainerEmpty(this.items);
    }

    @Override
    public boolean asa$isEmpty() {
        return this.asa$isEmpty;
    }
}
