package dev.waldq.mipp.item.gui;

import aztech.modern_industrialization.machines.recipe.MachineRecipe;
import aztech.modern_industrialization.util.TextHelper;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.value.IValue;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.LangUtil;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.ItemDisplayWidget;

import brachy.modularui.widgets.ScrollingTextWidget;
import brachy.modularui.widgets.layout.Flow;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;

public final class GuiUtils {
    public static ItemDisplayWidget emptyItemSlot() {
        return new ItemDisplayWidget().item(ItemStack.EMPTY);
    }

    public static FluidDisplayWidget emptyFluidSlot() {
        return new FluidDisplayWidget().value(FluidStack.EMPTY).background(Textures.MI_FLUID_SLOT);
    }

    public static ItemDisplayWidget itemIcon(ItemStack stack) {
        return itemSlot(stack)
                .background(IDrawable.EMPTY)
                .hoverBackground(IDrawable.EMPTY);
    }

    public static ItemDisplayWidget itemSlot(MachineRecipe.ItemInput input) {
        ItemStack[] stacks = Arrays.stream(input.ingredient().getItems())
                .map(s -> s.copyWithCount(input.amount()))
                .toArray(ItemStack[]::new);

        return itemSlot(stacks)
                .tooltipDynamic(tooltip -> {
                    if (stacks.length > 0) {
                        var chance = TextHelper.getProbabilityTooltip(input.probability(), true);
                        if (chance != null) tooltip.addLine(chance);
                    }
                });
    }

    public static ItemDisplayWidget itemSlot(MachineRecipe.ItemOutput output) {
        var stack = output.getStack();

        return itemSlot(stack)
                .tooltipDynamic(tooltip -> {
                    if (stack.isEmpty()) return;
                    var chance = TextHelper.getProbabilityTooltip(output.probability(), false);
                    if (chance != null) tooltip.addLine(chance);
                });
    }

    public static ItemDisplayWidget itemSlot(ItemStack[] stacks) {
        var value = new ObjectValue.Dynamic<>(
                ItemStack.class,
                () -> cycle(stacks, ItemStack.EMPTY),
                s -> {}
        );

        return itemSlot(value);
    }

    public static ItemDisplayWidget itemSlot(ItemStack stack) {
        var value = new ObjectValue.Dynamic<>(
                ItemStack.class,
                () -> stack,
                s -> {}
        );

        return itemSlot(value);
    }

    public static ItemDisplayWidget itemSlot(IValue<ItemStack> value) {
        return new ItemDisplayWidget()
                .item(value)
                .displayAmount(value.getValue().getCount() > 1)
                .tooltipAutoUpdate(true)
                .tooltipDynamic(t -> {
                    var stack = value.getValue();
                    if (stack.isEmpty()) return;
                    t.addFromItem(stack);
                });
    }

    public static FluidDisplayWidget fluidSlot(MachineRecipe.FluidInput input) {
        FluidStack[] stacks = Arrays.stream(input.fluid().getStacks())
                .map(s -> s.copyWithAmount(Math.toIntExact(input.amount())))
                .toArray(FluidStack[]::new);

        return fluidSlot(stacks)
                .tooltipDynamic(tooltip -> {
                    if (stacks.length > 0) {
                        var chance = TextHelper.getProbabilityTooltip(input.probability(), true);
                        if (chance != null) tooltip.addLine(chance);
                    }
                });
    }

    public static FluidDisplayWidget fluidSlot(MachineRecipe.FluidOutput output) {
        var stack = new FluidStack(output.fluid(), Math.toIntExact(output.amount()));
        return fluidSlot(stack)
                .tooltipDynamic(tooltip -> {
                    if (stack.isEmpty()) return;
                    var chance = TextHelper.getProbabilityTooltip(output.probability(), false);
                    if (chance != null) tooltip.addLine(chance);
                });
    }

    public static FluidDisplayWidget fluidSlot(FluidStack[] stacks) {
        var value = new ObjectValue.Dynamic<>(
                FluidStack.class,
                () -> cycle(stacks, FluidStack.EMPTY),
                s -> {}
        );

        return fluidSlot(value);
    }

    public static FluidDisplayWidget fluidSlot(FluidStack stack) {
        var value = new ObjectValue.Dynamic<>(
                FluidStack.class,
                () -> stack,
                s -> {}
        );

        return fluidSlot(value);
    }

    public static FluidDisplayWidget fluidSlot(IValue<FluidStack> value) {
        return new FluidDisplayWidget()
                .background(Textures.MI_FLUID_SLOT)
                .value(value)
                .displayAmount(false)
                .fluidTooltip(GuiUtils::fluidTooltip);
    }

    public static Widget<Flow> namedItemLikeWidget(ItemLike itemLike, Component comp) {
        return namedItemLikeWidget(itemLike, comp, 16);
    }

    public static Widget<Flow> namedItemLikeWidget(ItemLike itemLike, Component comp, int itemSize) {
        return namedItemLikeWidget(itemLike, comp, itemSize, itemSize);
    }

    public static Widget<Flow> namedItemLikeWidget(ItemLike itemLike, Component comp, int itemSize, int textHeight) {
        return Flow.row()
                .sizeRel(1f)
                .childPadding(4)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .child(new ItemDrawable(itemLike).asWidget().size(itemSize))
                .child(new ScrollingTextWidget(comp).height(textHeight).expanded());
    }

    public static Widget<Flow> namedItemLikeWidget(IDrawable drawable, Component comp) {
        return namedItemLikeWidget(drawable, comp, 16);
    }

    public static Widget<Flow> namedItemLikeWidget(IDrawable drawable, Component comp, int itemSize) {
        return namedItemLikeWidget(drawable, comp, itemSize, itemSize);
    }

    public static Widget<Flow> namedItemLikeWidget(IDrawable drawable, Component comp, int itemSize, int textHeight) {
        return Flow.row()
                .sizeRel(1f)
                .childPadding(4)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .child(drawable.asWidget().size(itemSize))
                .child(new ScrollingTextWidget(comp).height(textHeight).expanded());
    }

    public static void fluidTooltip(RichTooltip tooltip, FluidStack stack) {
        if (stack.isEmpty()) return;

        tooltip.addLine(stack.getHoverName());
        tooltip.addLine(
                Component.literal(stack.getAmount() + " mB")
                        .withStyle(ChatFormatting.GRAY)
        );
        if (Minecraft.getInstance().options.advancedItemTooltips) {
            tooltip.addLine(
                    Component.literal(
                            BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString()
                    ).withStyle(ChatFormatting.DARK_GRAY)
            );
        }
        tooltip.add(LangUtil.getFluidModName(stack));
    }

    private static <T> T cycle(T[] values, T fallback) {
        if (values.length == 0) return fallback;
        if (values.length == 1) return values[0];

        int i = (int) (System.currentTimeMillis() / 1000 % values.length);
        return values[i];
    }

    private GuiUtils() {}
}
