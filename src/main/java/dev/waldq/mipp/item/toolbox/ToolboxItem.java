package dev.waldq.mipp.item.toolbox;

import dev.waldq.mipp.item.toolbox.gui.ToolboxMenu;
import dev.waldq.mipp.item.toolbox.gui.screens.ToolboxWheelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

public class ToolboxItem extends Item {
    public ToolboxItem(Properties properties) {
        super(properties
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        var toolbox = player.getItemInHand(usedHand);


        if (player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer serverPlayer) {
                int slot = serverPlayer.getInventory().selected;

                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inv, otherPlayer) -> new ToolboxMenu(
                                id, inv, toolbox, slot
                        ),
                        toolbox.getHoverName()
                ), buf -> buf.writeVarInt(slot));
            }
        } else {
            if (level.isClientSide()) {
                Minecraft.getInstance().setScreen(new ToolboxWheelScreen(toolbox));
            }
        }
        return InteractionResultHolder.sidedSuccess(toolbox, level.isClientSide());
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && oldStack.is(newStack.getItem())) {
            var oldCopy = oldStack.copy();
            var newCopy = newStack.copy();

            oldCopy.remove(DataComponents.CONTAINER);
            newCopy.remove(DataComponents.CONTAINER);

            if (ItemStack.matches(oldCopy, newCopy)) {
                return false;
            }
        }

        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }
}
