package io.github.jfglzs.asa.feature.boxSplitter;

import com.google.common.util.concurrent.RateLimiter;
import fi.dy.masa.itemscroller.util.InventoryUtils;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.Mods;
import io.github.jfglzs.asa.utils.PlayerUtils;
import io.github.jfglzs.asa.utils.ShulkerUtils;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BoxSplitter {
    private static final RateLimiter LIMITER = RateLimiter.create(4.0);
    private static ItemStack itemToSplit = ItemStack.EMPTY;
    private static boolean isRunning = false;
    private static boolean canOpenBox = false;

    public static void addTask(ItemStack stack) {
        if (isRunning) {
            isRunning = false;
            itemToSplit = ItemStack.EMPTY;
            ChatHelper.actionBar(ChatHelper.c("g 已停止"));
            return;
        }

        if (! Mods.item_scroller) {
            ChatHelper.actionBar(ChatHelper.c("r 未安装ItemScroller"));
            return;
        }

        if (stack.isEmpty()) {
            ChatHelper.actionBar(ChatHelper.c("r 物品不可为空"));
            return;
        }

        isRunning = true;
        canOpenBox = true;
        itemToSplit = stack.copy();
    }

    public static void processBoxScreen() {
        if (! isRunning || itemToSplit.isEmpty())
            return;

        Screen screen = MCUtils.getScreen();
        if (screen instanceof ShulkerBoxScreen boxScreen) {
            var menu = boxScreen.getMenu();
            for (Slot slot : menu.slots) {
                ItemStack item = slot.getItem();
                if (item.isEmpty() || slot.container instanceof Inventory)
                    continue;
                if (fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreDurability(itemToSplit, item)) {
                    InventoryUtils.dropStack(boxScreen, slot.index);
                }
            }
            PlayerUtils.closeContainer();
        }
    }

    public static void tick() {
        if (LIMITER.tryAcquire() && canOpenBox) {
            if (! ShulkerUtils.findBoxToOpen(itemToSplit)) {
                ChatHelper.actionBar(ChatHelper.c("l 分离完成"));
                itemToSplit = ItemStack.EMPTY;
                isRunning = false;
                canOpenBox = false;
            }
        }
    }
}
