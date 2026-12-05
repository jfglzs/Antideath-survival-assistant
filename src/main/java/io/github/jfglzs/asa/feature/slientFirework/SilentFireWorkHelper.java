package io.github.jfglzs.asa.feature.slientFirework;

import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.PlayerUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

public class SilentFireWorkHelper {
    private static final Item FIREWORK_ITEM = Items.FIREWORK_ROCKET;

    public static void trigger() {
        InteractionHand hand = InteractionHand.MAIN_HAND;
        LocalPlayer player = MCUtils.getLocalPlayer();

        List<Integer> hotbar = PlayerUtils.getAllItemIndex(0, 8, s1 -> s1.is(FIREWORK_ITEM));
        List<Integer> inventory = PlayerUtils.getAllItemIndex(9, 36, s1 -> s1.is(FIREWORK_ITEM));
        int selectedSlot = PlayerUtils.getSelectedSlot();

        if (! hotbar.isEmpty()) {
            int willSelected = hotbar.getFirst();
            if (willSelected == selectedSlot)
                PlayerUtils.useItem(player, hand);
            else {
                PlayerUtils.setSelectedSlot(willSelected);
                PlayerUtils.useItem(player, hand);
                PlayerUtils.setSelectedSlot(selectedSlot);
            }
        }
        else if (! inventory.isEmpty()) {
            int willSwitch = inventory.getFirst();
            //~ if >=26.1 'ClickType' -> 'ContainerInput' {
            PlayerUtils.clickSlot(player.inventoryMenu.containerId, willSwitch, 0, net.minecraft.world.inventory.ContainerInput.SWAP, player);
            PlayerUtils.useItem(player, hand);
            PlayerUtils.clickSlot(player.inventoryMenu.containerId, willSwitch, 0, net.minecraft.world.inventory.ContainerInput.SWAP, player);
            //~}
        }
    }
}
