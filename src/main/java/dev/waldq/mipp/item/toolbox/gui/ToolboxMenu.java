package dev.waldq.mipp.item.toolbox.gui;

import dev.waldq.mipp.MIPPItems;
import dev.waldq.mipp.MIPPMenuTypes;
import dev.waldq.mipp.item.toolbox.utils.ToolboxItemHandler;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.items.ItemHandlerCopySlot;

import net.swedz.tesseract.neoforge.helper.gui.PlayerInventoryContainerMenu;

public class ToolboxMenu extends PlayerInventoryContainerMenu {
    private final ItemStack toolbox;
    public final int toolboxSlotIndex;

    public ToolboxMenu(int containerId, Inventory playerInventory, ItemStack toolbox, int toolboxSlotIndex) {
        super(MIPPMenuTypes.TOOLBOX_MENU.get(), containerId);

        this.toolbox = toolbox;
        this.toolboxSlotIndex = toolboxSlotIndex;

        var handler = new ToolboxItemHandler(toolbox);

        for (int i = 0; i < handler.getSlots(); i++) {
            this.addSlot(new ItemHandlerCopySlot(handler, i, 8 + (i % 9) * 18, 18 + (i / 9) * 22));
        }

        this.setupPlayerInventory(playerInventory, 8, 72, (inv, i, x, y) -> {
            if (i != toolboxSlotIndex) return new Slot(inv, i, x, y);
            return new Slot(inv, i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }
            };
        });
    }

    public ToolboxMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, new ItemStack(MIPPItems.TOOLBOX), buf.readVarInt());
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!stillValid(player)) return;
        if (clickType == ClickType.SWAP && button == toolboxSlotIndex) return;
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot.hasItem() && slot.mayPickup(player)) {
            ItemStack before = slot.getItem().copy();
            ItemStack rest = before.copy();

            boolean fromToolbox = index < ToolboxUtils.TOTAL_SLOTS;
            int start = fromToolbox ? ToolboxUtils.TOTAL_SLOTS : 0;
            int end = fromToolbox ? 54 : ToolboxUtils.TOTAL_SLOTS;

            if (!moveItemStackTo(rest, start, end, false)) return ItemStack.EMPTY;

            slot.set(rest);
            return before;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level().isClientSide()) return true;
        ItemStack current = player.getInventory().getItem(toolboxSlotIndex);
        return !current.isEmpty() && current == toolbox;
    }
}
