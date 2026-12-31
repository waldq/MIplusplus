package dev.waldq.mipp.item.toolbox.utils;

import dev.waldq.mipp.item.debugjournal.DebugJournalItem;
import dev.waldq.mipp.item.toolbox.ToolboxItem;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.items.ComponentItemHandler;

import static dev.waldq.mipp.item.toolbox.utils.ToolboxUtils.TOOL_SLOTS;
import static dev.waldq.mipp.item.toolbox.utils.ToolboxUtils.TOTAL_SLOTS;

public class ToolboxItemHandler extends ComponentItemHandler {

    public ToolboxItemHandler(ItemStack toolbox) {
        super(toolbox, DataComponents.CONTAINER, TOTAL_SLOTS);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot < TOOL_SLOTS ? 1 : super.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.isEmpty()
                || (
                super.isItemValid(slot, stack)
                        && (slot >= TOOL_SLOTS || stack.getMaxStackSize() == 1)
                        && !(stack.getItem() instanceof ToolboxItem)
                        && !(stack.getItem() instanceof DebugJournalItem)); // TODO remove when I come up with a better solution or when I move to vanilla screens
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot < TOOL_SLOTS && stack.getCount() > 1) {
            throw new IllegalArgumentException("Tool slots hold only one item");
        }
        super.setStackInSlot(slot, stack);
    }
}

