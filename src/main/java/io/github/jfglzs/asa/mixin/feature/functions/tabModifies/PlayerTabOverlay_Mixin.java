package io.github.jfglzs.asa.mixin.feature.functions.tabModifies;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.PlayerUtils;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlay_Mixin {
    @ModifyVariable(
            //? if >= 26.4 {
            /*method = "extractContents",
            *///?} elif >= 26.1 {
            method = "extractRenderState",
            //?} else {
            //method = "render",
            //?}
            at = @At(
                    value = "STORE",
                    ordinal = 0
            ),
            name = "playerInfos"
    )
    private List<PlayerInfo> extractRenderState(List<PlayerInfo> original) {
        if (! (Configs.Functions.TAP_FILTER.getBooleanValue() || Configs.Functions.TAP_HIDE_FAKE.getBooleanValue()))
            return original;

        ArrayList<PlayerInfo> list = new ArrayList<>();

        if (Configs.Functions.TAP_FILTER.getBooleanValue()) {
            for (PlayerInfo entry : original) {
                var name = PlayerUtils.getName(entry.getProfile());
                if (Configs.Functions.ENABLE_TAP_FILTER_WHITELIST.getBooleanValue()) {
                    if (Configs.isInList(name, Configs.Lists.TAP_FILTER_WHITELIST))
                        list.add(entry);
                }
                else if (Configs.Functions.ENABLE_TAP_FILTER_PREFIX.getBooleanValue()) {
                    if (Configs.Lists.TAP_FILTER_PREFIX.getStrings().stream().noneMatch(name::startsWith))
                        list.add(entry);
                }
                else {
                    if (! Configs.isInList(name, Configs.Lists.TAP_FILTER_BLACKLIST))
                        list.add(entry);
                }
            }
        }

        return list;
    }

    @WrapOperation(
            method = "getPlayerInfos",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"
            )
    )
    private Stream<PlayerInfo> getPlayerInfos(Stream<?> instance, Comparator<PlayerInfo> comparator, Operation<Stream<PlayerInfo>> original) {
        return original.call(instance, comparator).filter(info -> {
            if (Configs.Functions.TAP_HIDE_FAKE.getBooleanValue())
                return info.getLatency() != 0;
            return true;
        });
    }
}

