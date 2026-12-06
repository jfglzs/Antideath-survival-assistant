package io.github.jfglzs.asa.feature.slientItem;

import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.PlayerUtils;
import io.github.jfglzs.asa.utils.ShulkerUtils;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;

import java.util.List;

public class SilentItemHelper {
    private static final InteractionHand MAIN = InteractionHand.MAIN_HAND;
    private static final InteractionHand OFF = InteractionHand.OFF_HAND;
    private static Item target;

    public static boolean isOpeningBox = false;

    //~ if >= 26.1 'ClickType' -> 'ContainerInput' {
    public static void trigger(Item item) {
        target = item;

        LocalPlayer player = MCUtils.getLocalPlayer();
        List<Integer> hotbar = PlayerUtils.getAllItemIndex(0, 8, s1 -> s1.is(target));
        List<Integer> inventory = PlayerUtils.getAllItemIndex(9, 36, s1 -> s1.is(target));
        int selectedSlot = PlayerUtils.getSelectedSlot();

        if (! hotbar.isEmpty()) {
            int willSelected = hotbar.getFirst();
            if (willSelected == selectedSlot)
                PlayerUtils.useItem(player, MAIN);
            else {
                PlayerUtils.setSelectedSlot(willSelected);
                PlayerUtils.useItem(player, MAIN);
                PlayerUtils.setSelectedSlot(selectedSlot);
            }
        }
        else if (! inventory.isEmpty()) {
            int willSwitch = inventory.getFirst();
            int containerId = player.inventoryMenu.containerId;
            PlayerUtils.clickSlot(containerId, willSwitch, 40, net.minecraft.world.inventory.ContainerInput.SWAP, player);
            PlayerUtils.useItem(player, OFF);
            PlayerUtils.clickSlot(containerId, willSwitch, 40, net.minecraft.world.inventory.ContainerInput.SWAP, player);
        }
        else if (Configs.Functions.SILENT_FIREWORK_OR_PEARL_BOX_RESTROCK.getBooleanValue()) {
            isOpeningBox = ShulkerUtils.findBoxToOpen(target);
        }
    }

    public static void processBoxScreen() {
        if (isOpeningBox && MCUtils.getScreen() instanceof AbstractContainerScreen<?> boxScreen) {
            LocalPlayer player = MCUtils.getLocalPlayer();
            var menu = boxScreen.getMenu();
            int containerId = menu.containerId;

            for (Slot slot : menu.slots) {
                if (slot.getItem().is(target)) {
                    PlayerUtils.clickSlot(containerId, slot.index, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, player);
                    trigger(target);
                    break;
                }
            }

            isOpeningBox = false;
            PlayerUtils.closeContainer();
        }
    }
    //~}
}
