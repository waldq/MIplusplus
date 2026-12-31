package dev.waldq.mipp.item.toolbox;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.MIPPTags;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.common.ItemAbility;

import net.swedz.tesseract.neoforge.helper.ColorHelper;
import net.swedz.tesseract.neoforge.item.DynamicDyedItem;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ToolboxItem extends Item implements DynamicDyedItem {
    public ToolboxItem(Properties properties) {
        super(properties
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
    }

    private static ItemStack getSelectedStackOrEmpty(ItemStack toolbox) {
        return ToolboxUtils.getSelectedStackOrEmpty(toolbox);
    }

    private static int getSelectedIndexOrSelf(ItemStack toolbox) {
        return toolbox.getOrDefault(MIPPComponents.TOOLBOX_SELECTED_SLOT, ToolboxUtils.TOTAL_SLOTS);
    }

    private static void saveChanged(ItemStack toolbox, int slot, ItemStack before, ItemStack after, Entity entity) {
        if (ItemStack.matches(before, after)) return;
        ToolboxUtils.saveStackIntoToolbox(toolbox, after, slot);
        if (!entity.level().isClientSide() && entity instanceof Player player) player.getInventory().setChanged();
    }

    @Override
    public float getDestroySpeed(@NonNull ItemStack stack, @NonNull BlockState state) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.getDestroySpeed(stack, state) : selected.getDestroySpeed(state);
    }

    @Override
    public boolean isCorrectToolForDrops(@NonNull ItemStack stack, @NonNull BlockState state) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.isCorrectToolForDrops(stack, state) : selected.isCorrectToolForDrops(state);
    }

    @Override
    public int getEnchantmentLevel(@NonNull ItemStack stack, @NonNull Holder<Enchantment> enchantment) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.getEnchantmentLevel(stack, enchantment) : selected.getEnchantmentLevel(enchantment);
    }

    @Override
    @NonNull
    public ItemEnchantments getAllEnchantments(@NonNull ItemStack stack, HolderLookup.@NonNull RegistryLookup<Enchantment> lookup) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.getAllEnchantments(stack, lookup) : selected.getAllEnchantments(lookup);
    }

    @Override
    public boolean canDisableShield(@NonNull ItemStack stack, @NonNull ItemStack shield, @NonNull LivingEntity entity, @NonNull LivingEntity attacker) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.canDisableShield(stack, shield, entity, attacker) : selected.canDisableShield(shield, entity, attacker);
    }

    @Override
    public boolean canPerformAction(@NonNull ItemStack stack, @NonNull ItemAbility action) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.canPerformAction(stack, action) : selected.canPerformAction(action);
    }

    @Override
    public int getBarColor(@NonNull ItemStack stack) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.getBarColor(stack) : selected.getBarColor();
    }

    @Override
    public int getBarWidth(@NonNull ItemStack stack) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? super.getBarWidth(stack) : selected.getBarWidth();
    }

    @Override
    public boolean isBarVisible(@NonNull ItemStack stack) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        return !selected.isEmpty() && selected.isBarVisible();
    }

    @Override
    public boolean hurtEnemy(@NonNull ItemStack stack, @NonNull LivingEntity target, @NonNull LivingEntity attacker) {
        ItemStack tool = getSelectedStackOrEmpty(stack);
        if (tool.isEmpty()) return super.hurtEnemy(stack, target, attacker);

        int slot = getSelectedIndexOrSelf(stack);
        ItemStack before = tool.copy();
        boolean result = tool.getItem().hurtEnemy(tool, target, attacker);
        saveChanged(stack, slot, before, tool, attacker);
        return result;
    }

    @Override
    public void postHurtEnemy(@NonNull ItemStack stack, @NonNull LivingEntity target, @NonNull LivingEntity attacker) {
        ItemStack tool = getSelectedStackOrEmpty(stack);
        if (tool.isEmpty()) {
            super.postHurtEnemy(stack, target, attacker);
            return;
        }
        int slot = getSelectedIndexOrSelf(stack);
        ItemStack before = tool.copy();
        tool.getItem().postHurtEnemy(tool, target, attacker);
        saveChanged(stack, slot, before, tool, attacker);
    }

    @Override
    @NonNull
    public InteractionResult interactLivingEntity(@NonNull ItemStack stack, @NonNull Player player, @NonNull LivingEntity target, @NonNull InteractionHand hand) {
        ItemStack tool = getSelectedStackOrEmpty(stack);
        if (tool.isEmpty()) return super.interactLivingEntity(stack, player, target, hand);

        int slot = getSelectedIndexOrSelf(stack);
        ItemStack before = tool.copy();
        InteractionResult result = tool.interactLivingEntity(player, target, hand);
        saveChanged(stack, slot, before, tool, player);
        return result;
    }

    @Override
    public void inventoryTick(@NonNull ItemStack stack, @NonNull Level level, @NonNull Entity entity, int slot, boolean held) {
        if (level.isClientSide()) return;

        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) return;

        List<ItemStack> items = null;

        int index = getSelectedIndexOrSelf(stack);
        int limit = Math.min(contents.getSlots(), ToolboxUtils.TOTAL_SLOTS);

        for (int i = 0; i < limit; i++) {
            ItemStack tool = contents.getStackInSlot(i);
            if (tool.isEmpty() || !tool.is(MIPPTags.Items.TOOLBOX_TICKING) || tool.getItem() instanceof ToolboxItem)
                continue;

            ItemStack before = tool.copy();
            tool.inventoryTick(level, entity, slot, held && i == index);
            if (!ItemStack.matches(before, tool)) {
                if (items == null) items = contents.stream().collect(Collectors.toCollection(ArrayList::new));
                items.set(i, tool);
            }
        }
        if (items != null) {
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));

            if (index >= 0 && index < items.size() && items.get(index).isEmpty()) {
                stack.remove(MIPPComponents.TOOLBOX_SELECTED_SLOT);
            }

            if (entity instanceof Player player) {
                player.getInventory().setChanged();
            }
        }
    }

    @Override
    @NonNull
    public ItemAttributeModifiers getDefaultAttributeModifiers(@NonNull ItemStack stack) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        if (selected.isEmpty()) return super.getDefaultAttributeModifiers(stack);

        ItemAttributeModifiers modifiers = selected.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return modifiers.modifiers().isEmpty() ? selected.getItem().getDefaultAttributeModifiers(selected) : modifiers;
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NonNull ItemStack oldStack, @NonNull ItemStack newStack, boolean slotChanged) {
        return !Objects.equals(
                oldStack.get(DataComponents.DYED_COLOR),
                newStack.get(DataComponents.DYED_COLOR)
        ) || !ToolboxUtils.getSelectedStackOrSelf(oldStack).is(ToolboxUtils.getSelectedStackOrSelf(newStack).getItem());
    }

    @Override
    public boolean shouldCauseBlockBreakReset(@NonNull ItemStack oldStack, ItemStack newStack) {
        if (!newStack.is(this)) return super.shouldCauseBlockBreakReset(oldStack, newStack);

        if (getSelectedIndexOrSelf(oldStack) != getSelectedIndexOrSelf(newStack)) return true;

        ItemStack oldSelected = getSelectedStackOrEmpty(oldStack);
        ItemStack newSelected = getSelectedStackOrEmpty(newStack);
        if (oldSelected.isEmpty() || newSelected.isEmpty()) return oldSelected.isEmpty() != newSelected.isEmpty();

        return oldSelected.shouldCauseBlockBreakReset(newSelected);
    }

    @Override
    public boolean isEnchantable(@NonNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean isNotReplaceableByPickAction(@NonNull ItemStack stack, @NonNull Player player, int inventorySlot) {
        return true;
    }

    @Override
    public void appendHoverText(@NonNull ItemStack stack, @NonNull TooltipContext context, @NonNull List<Component> tooltip, @NonNull TooltipFlag flag) {
        ItemStack selected = getSelectedStackOrEmpty(stack);
        if (!selected.isEmpty()) {
            tooltip.add(MIPP.text().toolbox().selected(selected));
        }
    }

    @Override
    public int getDefaultDyeColor() {
        return ColorHelper.getVibrantColor(DyeColor.RED);
    }

    @Override
    public int getDyeColor(DyeColor dyeColor) {
        return ColorHelper.getVibrantColor(dyeColor);
    }
}
