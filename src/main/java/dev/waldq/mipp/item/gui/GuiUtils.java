package dev.waldq.mipp.item.gui;

import aztech.modern_industrialization.machines.recipe.MachineRecipe;
import aztech.modern_industrialization.util.FluidHelper;
import aztech.modern_industrialization.util.TextHelper;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.value.IValue;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.viewport.ModularGuiContext;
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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

        return itemSlot(cyclingValue(ItemStack.class, stacks, ItemStack.EMPTY), input.probability(), true);
    }

    public static ItemDisplayWidget itemSlot(MachineRecipe.ItemOutput output) {
        return itemSlot(new ObjectValue<>(ItemStack.class, output.getStack()), output.probability(), false);
    }

    public static ItemDisplayWidget itemSlot(ItemStack[] stacks) {
        return itemSlot(cyclingValue(ItemStack.class, stacks, ItemStack.EMPTY));
    }

    public static ItemDisplayWidget itemSlot(ItemStack stack) {
        return itemSlot(new ObjectValue<>(ItemStack.class, stack), 1f, false);
    }

    public static ItemDisplayWidget itemSlot(IValue<ItemStack> value) {
        return itemSlot(value, 1f, false);
    }

    public static ItemDisplayWidget itemSlot(IValue<ItemStack> value, float probability, boolean input) {
        return new ItemDisplayWidget() {
            @Override
            public void drawForeground(ModularGuiContext ctx) {
                if (!isHovering() || !ctx.isMouseItemEmpty() || ctx.getUISettings().drawTooltipExternally()) return;
                ItemStack stack = value.getOrDefault(ItemStack.EMPTY);
                if (stack.isEmpty()) return;
                ctx.getGraphics().renderTooltip(
                        ctx.getFont(), getItemTooltipLines(stack, probability, input), stack.getTooltipImage(), stack, ctx.getAbsMouseX(), ctx.getAbsMouseY()
                );
            }
        }
                .item(value)
                .displayAmount(true)
                .tooltipAutoUpdate(true)
                .tooltipDynamic(t -> {
                    ItemStack stack = value.getOrDefault(ItemStack.EMPTY);
                    getItemTooltipLines(stack, probability, input).forEach(t::addLine);
                });
    }

    public static FluidDisplayWidget fluidSlot(MachineRecipe.FluidInput input) {
        FluidStack[] stacks = Arrays.stream(input.fluid().getStacks())
                .map(s -> s.copyWithAmount(Math.toIntExact(input.amount())))
                .toArray(FluidStack[]::new);

        return fluidSlot(cyclingValue(FluidStack.class, stacks, FluidStack.EMPTY), input.probability(), true);
    }

    public static FluidDisplayWidget fluidSlot(MachineRecipe.FluidOutput output) {
        FluidStack stack = new FluidStack(output.fluid(), Math.toIntExact(output.amount()));
        return fluidSlot(new ObjectValue<>(FluidStack.class, stack), output.probability(), false);
    }

    public static FluidDisplayWidget fluidSlot(FluidStack[] stacks) {
        return fluidSlot(cyclingValue(FluidStack.class, stacks, FluidStack.EMPTY), 1f, false);
    }

    public static FluidDisplayWidget fluidSlot(FluidStack stack) {
        return fluidSlot(new ObjectValue<>(FluidStack.class, stack), 1f, false);
    }

    public static FluidDisplayWidget fluidSlot(IValue<FluidStack> value, float probability, boolean input) {
        return new FluidDisplayWidget() {
            @Override
            public void drawForeground(ModularGuiContext ctx) {
                if (!isHovering() || !ctx.isMouseItemEmpty() || ctx.getUISettings().drawTooltipExternally()) return;
                FluidStack stack = value.getOrDefault(FluidStack.EMPTY);
                if (stack.isEmpty()) return;
                ctx.getGraphics().renderComponentTooltip(
                        ctx.getFont(), getFluidTooltipLines(stack, probability, input), ctx.getAbsMouseX(), ctx.getAbsMouseY()
                );
            }
        }
                .background(Textures.MI_FLUID_SLOT)
                .value(value)
                .displayAmount(false)
                .fluidTooltip((tooltip, stack) ->
                        getFluidTooltipLines(stack, probability, input).forEach(tooltip::addLine));
    }

    public static Widget<Flow> namedItemLikeWidget(ItemLike itemLike, Component comp) {
        return namedItemLikeWidget(itemLike, comp, 16);
    }

    public static Widget<Flow> namedItemLikeWidget(ItemLike itemLike, Component comp, int itemSize) {
        return namedItemLikeWidget(itemLike, comp, itemSize, itemSize);
    }

    public static Widget<Flow> namedItemLikeWidget(ItemLike itemLike, Component comp, int itemSize, int textHeight) {
        return namedItemLikeWidget(new ItemDrawable(itemLike), comp, itemSize, textHeight);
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
        getFluidTooltipLines(stack, 1f, false).forEach(tooltip::addLine);
    }

    private static <T> T cycle(T[] values, T fallback) {
        if (values.length == 0) return fallback;
        if (values.length == 1) return values[0];

        int i = (int) (System.currentTimeMillis() / 1000 % values.length);
        return values[i];
    }

    private static <T> IValue<T> cyclingValue(Class<T> type, T[] values, T empty) {
        return new ObjectValue.Dynamic<>(
                type,
                () -> cycle(values, empty),
                v -> {}
        );
    }

    private static void addChance(List<Component> lines, float probability, boolean input) {
        Component chance = TextHelper.getProbabilityTooltip(probability, input);
        if (chance != null) lines.add(chance.copy().withStyle(ChatFormatting.GOLD));
    }

    private static List<Component> getItemTooltipLines(ItemStack stack, float probability, boolean input) {
        if (stack.isEmpty()) return List.of();
        List<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
        addChance(lines, probability, input);
        return lines;
    }

    private static List<Component> getFluidTooltipLines(FluidStack stack, float probability, boolean input) {
        if (stack.isEmpty()) return List.of();

        List<Component> lines = new ArrayList<Component>();
        lines.add(stack.getHoverName());
        lines.add(FluidHelper.getFluidAmount(stack.getAmount()).withStyle(ChatFormatting.GRAY));
        addChance(lines, probability, input);

        if (Minecraft.getInstance().options.advancedItemTooltips) {
            lines.add(
                    Component.literal(
                            BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString()
                    ).withStyle(ChatFormatting.DARK_GRAY)
            );
        }

        lines.add(LangUtil.getFluidModName(stack));
        return lines;
    }

    private GuiUtils() {}
}
