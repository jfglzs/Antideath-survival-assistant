package io.github.jfglzs.asa.feature.autoWasteClean;

import fi.dy.masa.itemscroller.util.InventoryUtils;
import io.github.jfglzs.asa.AsaMod;
import io.github.jfglzs.asa.config.Configs;
import io.github.jfglzs.asa.config.options.AutoCleanWasteMode;
import io.github.jfglzs.asa.events.OpenScreenEvent;
import io.github.jfglzs.asa.feature.boxRestock.BoxRestockMannager;
import io.github.jfglzs.asa.utils.ChatHelper;
import io.github.jfglzs.asa.utils.MCUtils;
import io.github.jfglzs.asa.utils.Mods;
import io.github.jfglzs.asa.utils.PlayerUtils;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AutoWasteCleanProcessor {
    public static void init() {
        OpenScreenEvent.INSTANCE.register(s -> process());
    }

    /**
     * InventoryScreen(玩家背包)
     * ChestMenu(箱子末影箱)
     */
    public static void process() {
        if (Configs.Functions.ENABLE_AUTO_WASTE_CLEAN.getBooleanValue()) {
            //兼容快捷盒子补货
            var screen = MCUtils.getScreen();

            if (screen instanceof ShulkerBoxScreen && BoxRestockMannager.context != null)
                return;

            if (screen instanceof AbstractContainerScreen<?> container) {
                var menu = container.getMenu();
                var player = MCUtils.getMinecraft().player;
                if (! PlayerUtils.isSurvivalMode(player))
                    return;

                if (! Mods.item_scroller) {
                    ChatHelper.actionBar(ChatHelper.c("r 未安装ItemScroller"));
                    return;
                }

                var mode = Configs.Functions.AUTO_WASTE_CLEAN_MODE.getOptionListValue();

                for (Slot slot : menu.slots) {
                    ItemStack stack = slot.getItem();
                    boolean isInv = slot.container instanceof Inventory;
                    if (stack.isEmpty() || ! shouldDrop(stack))
                        continue;

                    if (menu instanceof InventoryMenu && mode == AutoCleanWasteMode.DROP) {
                        InventoryUtils.dropStack(container, slot.index);
                        AsaMod.debugMessage(() -> "Dropped Inventory container for slot " + slot.index);
                    }
                    else if (menu instanceof ChestMenu && isInv) {
                        InventoryUtils.tryMoveStacks(slot, container, true, true, false);
                        AsaMod.debugMessage(() -> "Moved Inventory Item to container for slot " + slot.index);
                    }
                }

                ChatHelper.actionBar(ChatHelper.c("l 清理完成"));
                player.closeContainer();
            }
        }
    }

    private static boolean shouldDrop(ItemStack stack) {
        String id = MCUtils.getItemID(stack.getItem());

        if (! PlayerUtils.isShulkerBox(stack)) {
            if (Configs.Functions.ENABLE_AUTO_WASTE_CLEAN_BLACKLIST.getBooleanValue())
                return ! Configs.isInList(id, Configs.Lists.AUTO_WASTE_CLEAN_BLACKLIST);
            else if (Configs.Functions.ENABLE_AUTO_WASTE_CLEAN_WHITELIST.getBooleanValue())
                return Configs.isInList(id, Configs.Lists.AUTO_WASTE_CLEAN_WHITELIST);

            return true;
        }

        for (ItemStack boxStack : PlayerUtils.getBoxItemStacks(stack)) {
            if (boxStack.isEmpty())
                continue;
            if (! shouldDrop(boxStack))
                return false;
        }

        return true;
    }

    public static void saveItemToList() {
        Set<String> items = new HashSet<>();
        for (ItemStack stack : PlayerUtils.getInventory()) {
            if (stack.isEmpty())
                continue;
            if (PlayerUtils.isShulkerBox(stack)) {
                for (ItemStack boxStack : PlayerUtils.getBoxItemStacks(stack)) {
                    if (stack.isEmpty())
                        continue;
                    items.add(MCUtils.getItemID(boxStack.getItem()));
                }
            }
            else {
                items.add(MCUtils.getItemID(stack.getItem()));
            }
        }



        boolean bl1 = Configs.Functions.ENABLE_AUTO_WASTE_CLEAN_BLACKLIST.getBooleanValue();
        boolean bl2 = Configs.Functions.ENABLE_AUTO_WASTE_CLEAN_WHITELIST.getBooleanValue();

        if (bl1 || bl2) {
            items.addAll(bl1 ? Configs.Lists.AUTO_WASTE_CLEAN_BLACKLIST.getStrings() : Configs.Lists.AUTO_WASTE_CLEAN_WHITELIST.getStrings());
            List<String> strings = items.stream().toList();
            if (bl1) {
                Configs.Lists.AUTO_WASTE_CLEAN_BLACKLIST.setStrings(strings);
                ChatHelper.actionBar(ChatHelper.c("l 成功将玩家物品栏保存至黑名单"));
            }
            else {
                Configs.Lists.AUTO_WASTE_CLEAN_WHITELIST.setStrings(strings);
                ChatHelper.actionBar(ChatHelper.c("l 成功将玩家物品栏保存至白名单"));
            }

            AsaMod.debugMessage(() -> "Saved Items to List \n " + strings);
        }
    }
}
