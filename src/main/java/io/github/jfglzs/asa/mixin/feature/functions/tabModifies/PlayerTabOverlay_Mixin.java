package io.github.jfglzs.asa.mixin.feature.functions.tabModifies;

import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.PlayerUtils;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlay_Mixin {
    @ModifyVariable(
            //~ if >= 26.1 'render' -> 'extractRenderState' {
            method = "extractRenderState",
            //~}
            at = @At(
                    value = "STORE",
                    ordinal = 0
            )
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

        if (Configs.Functions.TAP_HIDE_FAKE.getBooleanValue())
            return list.stream().filter(info -> info.getLatency() != 0).toList();

        return list;
    }
}

