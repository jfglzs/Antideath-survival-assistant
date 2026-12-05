package io.github.jfglzs.asa.feature.slientFirework;

import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.PlayerUtils;
import io.github.jfglzs.asa.utils.ShulkerUtils;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

public class SilentFireWorkHelper {
    private static final Item FIREWORK_ITEM = Items.FIREWORK_ROCKET;
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;

    private static boolean isOpeningBox = false;

    //~ if >=26.1 'ClickType' -> 'ContainerInput' {
    public static void trigger() {
        LocalPlayer player = MCUtils.getLocalPlayer();

        List<Integer> hotbar = PlayerUtils.getAllItemIndex(0, 8, s1 -> s1.is(FIREWORK_ITEM));
        List<Integer> inventory = PlayerUtils.getAllItemIndex(9, 36, s1 -> s1.is(FIREWORK_ITEM));
        int selectedSlot = PlayerUtils.getSelectedSlot();

        if (! hotbar.isEmpty()) {
            int willSelected = hotbar.getFirst();
            if (willSelected == selectedSlot)
                PlayerUtils.useItem(player, HAND);
            else {
                PlayerUtils.setSelectedSlot(willSelected);
                PlayerUtils.useItem(player, HAND);
                PlayerUtils.setSelectedSlot(selectedSlot);
            }
        }
        else if (! inventory.isEmpty()) {
            int willSwitch = inventory.getFirst();
            PlayerUtils.clickSlot(player.inventoryMenu.containerId, willSwitch, 0, net.minecraft.world.inventory.ContainerInput.SWAP, player);
            PlayerUtils.useItem(player, HAND);
            PlayerUtils.clickSlot(player.inventoryMenu.containerId, willSwitch, 0, net.minecraft.world.inventory.ContainerInput.SWAP, player);
        }
        else if (Configs.Functions.SILENT_FIREWORK_BOX_RESTROCK.getBooleanValue()) {
            isOpeningBox = ShulkerUtils.findBoxToOpen(FIREWORK_ITEM);
        }
    }

    public static void processBoxScreen() {
        if (isOpeningBox && MCUtils.getScreen() instanceof AbstractContainerScreen<?> boxScreen) {
            LocalPlayer player = MCUtils.getLocalPlayer();
            var menu = boxScreen.getMenu();
            int containerId = menu.containerId;

            for (Slot slot : menu.slots) {
                if (slot.getItem().is(FIREWORK_ITEM)) {
                    PlayerUtils.clickSlot(containerId, slot.index, 0, ContainerInput.QUICK_MOVE, player);
                    PlayerUtils.useItem(player, HAND);
                    break;
                }
            }

            PlayerUtils.closeContainer();
        }
    }
    //~}
}
