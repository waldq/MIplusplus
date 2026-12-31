package dev.waldq.mipp.item.toolbox.utils;

import dev.waldq.mipp.MIPPComponents;

import dev.waldq.mipp.item.toolbox.ToolboxItem;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;
import java.util.function.Supplier;

public class ToolboxUtils {
    public static final int TOOL_SLOTS = 9;
    public static final int TOTAL_SLOTS = 18;
    public static final int TOTAL_SLOTS_HALF = TOTAL_SLOTS / 2;

    public static int getPrioritySlotOrSelf(ItemStack toolbox, Level level, BlockHitResult hit) {
        if (!(toolbox.has(DataComponents.CONTAINER) && toolbox.getItem() instanceof ToolboxItem)) return TOTAL_SLOTS;

        var contents = toolbox.get(DataComponents.CONTAINER);
        if (contents == null || contents.getSlots() == 0) return TOTAL_SLOTS;
        int limit = Math.min(contents.getSlots(), TOOL_SLOTS);

        var priorities = toolbox.get(MIPPComponents.TOOLBOX_PRIORITIES);
        List<ResourceLocation> pr = priorities == null || priorities.priorities() == null
                ? List.of()
                : priorities.priorities().getOrDefault(TargetType.getTypeFor(level, hit), List.of());

        for (ResourceLocation resloc : pr) {
            for (int i = 0; i < limit; i++) {
                ItemStack stack = contents.getStackInSlot(i);
                if (!stack.isEmpty() && resloc.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                    return i;
                }
            }
        }

        for (int i = 0; i < limit; i++) {
            if (!contents.getStackInSlot(i).isEmpty()) return i;
        }

        return TOTAL_SLOTS;
    }

    public static ItemStack getHeldToolboxOrEmpty(Player player) {
        if (player.getMainHandItem().getItem() instanceof ToolboxItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof ToolboxItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    public static ItemStack getSelectedStackOrEmpty(ItemStack toolbox) {
        if (!(toolbox.getItem() instanceof ToolboxItem)) return ItemStack.EMPTY;
        var selected = toolbox.get(MIPPComponents.TOOLBOX_SELECTED_SLOT);
        if (selected == null || selected < 0 || selected >= TOTAL_SLOTS) return ItemStack.EMPTY;

        var contents = toolbox.get(DataComponents.CONTAINER);
        if (contents == null || contents.getSlots() == 0 || selected >= contents.getSlots()) return ItemStack.EMPTY;
        return contents.getStackInSlot(selected);
    }

    public static ItemStack getSelectedStackOrSelf(ItemStack toolbox) {
        ItemStack selected = getSelectedStackOrEmpty(toolbox);
        return selected.isEmpty() ? toolbox : selected;
    }

    public static void saveStackIntoToolbox(ItemStack toolbox, ItemStack toSave, int index) {
        if (!(toolbox.getItem() instanceof ToolboxItem)) return;
        var handler = new ToolboxItemHandler(toolbox);
        handler.setStackInSlot(index, toSave);
        if (toSave.isEmpty() && toolbox.getOrDefault(MIPPComponents.TOOLBOX_SELECTED_SLOT, -1) == index)
            toolbox.remove(MIPPComponents.TOOLBOX_SELECTED_SLOT);
    }

    public static class Actions {
        public static <T> T runWithSwappedHand(Player player, InteractionHand hand, Supplier<T> action) {
            return run(player, hand, action, true);
        }

        public static <T> T runWithBothHandsSwapped(Player player, InteractionHand hand, Supplier<T> action) {
            return runWithSwappedHand(player, hand, () -> runWithSwappedHand(player, hand == InteractionHand.MAIN_HAND
                    ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, action));
        }

        public static <T> T runWithSwappedHandReadOnly(Player player, InteractionHand hand, Supplier<T> action) {
            return run(player, hand, action, false);
        }

        private static <T> T run(Player player, InteractionHand hand, Supplier<T> action, boolean write) {
            Inventory inventory = player.getInventory();
            boolean isMainHand = hand == InteractionHand.MAIN_HAND;

            NonNullList<ItemStack> stacks = isMainHand ? inventory.items : inventory.offhand;
            int index = isMainHand ? inventory.selected : 0;

            ItemStack toolbox = stacks.get(index);
            ItemStack selected = getSelectedStackOrEmpty(toolbox);
            if (selected.isEmpty()) return action.get();

            int slot = toolbox.get(MIPPComponents.TOOLBOX_SELECTED_SLOT);
            ItemStack before = write ? selected.copy() : ItemStack.EMPTY;

            AbstractContainerMenu menu = player instanceof ServerPlayer serverPlayer ? serverPlayer.containerMenu : null;
            boolean pausedHere = menu != null && !menu.suppressRemoteUpdates;
            if (pausedHere) menu.suppressRemoteUpdates();

            try {
                stacks.set(index, selected); // replace toolbox with selected item virtually

                try {
                    return action.get();
                } finally {
                    ItemStack after = stacks.set(index, toolbox); // place the toolbox back and update the used item
                    if (write && after != toolbox && !ItemStack.matches(before, after)) {
                        var handler = new ToolboxItemHandler(toolbox);
                        if (after.isEmpty() || (handler.isItemValid(slot, after)
                                && after.getCount() <= Math.min(handler.getSlotLimit(slot), after.getMaxStackSize()))
                        ) {
                            saveStackIntoToolbox(toolbox, after, slot);
                        } else {
                            saveStackIntoToolbox(toolbox, ItemStack.EMPTY, slot);
                            if (!player.level().isClientSide()) ItemHandlerHelper.giveItemToPlayer(player, after);
                        }

                        if (!player.level().isClientSide()) inventory.setChanged();
                    }
                }
            } finally {
                if (pausedHere) menu.resumeRemoteUpdates();
            }
        }

        private Actions() {}
    }

    private ToolboxUtils() {}
}
