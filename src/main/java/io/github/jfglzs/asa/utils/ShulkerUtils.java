package io.github.jfglzs.asa.utils;

import fi.dy.masa.malilib.util.InventoryUtils;
import net.kyrptonaught.quickshulker.network.OpenShulkerPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Predicate;

public class ShulkerUtils {
    public static void open(int index) {
        if (Mods.quickshulker) {
            OpenShulkerPacket.sendOpenPacket(index);
            return;
        }
        ChatHelper.actionBar(ChatHelper.c("r 未安装快捷潜影盒"));
    }

    public static boolean findBoxToOpen(Predicate<ItemStack> filter) {
        List<Integer> boxes = PlayerUtils.getAllBoxIndex(9, 36);

        for (int index : boxes) {
            ItemStack boxStack = PlayerUtils.getInventory().get(index);
            if (PlayerUtils.isBoxEmpty(boxStack))
                continue;
            for (ItemStack boxItemStack : PlayerUtils.getBoxItemStacks(boxStack)) {
                if (filter.test(boxItemStack)) {
                    ShulkerUtils.open(index);
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean findBoxToOpen(Item item) {
        return findBoxToOpen(itemStack -> itemStack.is(item));
    }

    public static boolean findBoxToOpen(ItemStack item) {
        if (item == null || item.isEmpty())
            return false;
        return findBoxToOpen(itemStack -> InventoryUtils.areStacksEqualIgnoreDurability(itemStack, item));
    }


    public static boolean findEnderToOpen() {
        List<Integer> index = PlayerUtils.getAllItemIndex(9, 36, s -> s.is(Items.ENDER_CHEST));

        if (! index.isEmpty()) {
            ShulkerUtils.open(index.getFirst());
            return true;
        }

        return false;
    }
}
