package dev.waldq.mipp.item.toolbox;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.toolbox.gui.ToolboxMenu;
import dev.waldq.mipp.item.toolbox.gui.screens.ToolboxPriorityScreen;
import dev.waldq.mipp.item.toolbox.gui.screens.ToolboxWheelScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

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
                Screen screen;
                if (Screen.hasAltDown()) {
                    screen = new ToolboxPriorityScreen(toolbox);
                } else {
                    screen = new ToolboxWheelScreen(toolbox);
                }
                Minecraft.getInstance().setScreen(screen);
            }
        }
        return InteractionResultHolder.sidedSuccess(toolbox, level.isClientSide());
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        var toolbox = ToolboxUtils.getSelectedStackOrEmpty(stack);
        if (toolbox.isEmpty()) return super.getDestroySpeed(stack, state);

        return toolbox.getDestroySpeed(state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        var toolbox = ToolboxUtils.getSelectedStackOrEmpty(stack);
        if (toolbox.isEmpty()) return super.isCorrectToolForDrops(stack, state);

        return toolbox.isCorrectToolForDrops(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        var slot = stack.get(MIPPComponents.TOOLBOX_SELECTED_SLOT);
        var selected = ToolboxUtils.getSelectedStackOrEmpty(stack);

        if (slot == null || selected.isEmpty() || !(entity instanceof Player player)) {
            return super.mineBlock(stack, level, state, pos, entity);
        }

        if (!level.isClientSide()) {
            selected.mineBlock(level, state, pos, player);
            ToolboxUtils.saveStackIntoToolbox(stack, selected, slot);
        }
        return false;
    }

    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        var toolbox = ToolboxUtils.getSelectedStackOrEmpty(stack);
        if (toolbox.isEmpty()) return super.getEnchantmentLevel(stack, enchantment);
        return toolbox.getEnchantmentLevel(enchantment);
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        var toolbox = ToolboxUtils.getSelectedStackOrEmpty(stack);
        if (toolbox.isEmpty()) return super.getAllEnchantments(stack, lookup);
        return toolbox.getAllEnchantments(lookup);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && oldStack.is(newStack.getItem())) {
            var oldCopy = oldStack.copy();
            var newCopy = newStack.copy();

            oldCopy.remove(DataComponents.CONTAINER);
            newCopy.remove(DataComponents.CONTAINER);

            oldCopy.remove(MIPPComponents.TOOLBOX_PRIORITIES);
            newCopy.remove(MIPPComponents.TOOLBOX_PRIORITIES);

            if (ItemStack.matches(oldCopy, newCopy)) {
                return false;
            }
        }

        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }
}
