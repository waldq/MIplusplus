package dev.waldq.mipp.item.debugjournal.gui.row.expanded;

import aztech.modern_industrialization.compat.rei.machines.MachineCategoryParams;
import aztech.modern_industrialization.inventory.SlotPositions;
import aztech.modern_industrialization.machines.guicomponents.ProgressBar;
import aztech.modern_industrialization.machines.recipe.MachineRecipe;

import brachy.modularui.drawable.UITexture;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.ItemDisplayWidget;

import dev.waldq.mipp.item.gui.GuiUtils;

import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.function.Function;
import java.util.function.Supplier;

public class MachineRecipeWidget extends ParentWidget<MachineRecipeWidget> {

    public MachineRecipeWidget(RecipeHolder<MachineRecipe> holder, MachineCategoryParams params, MachineCategoryParams.Dimensions dimensions) {
        MachineRecipe recipe = holder.value();

        itemSlots(
                recipe.itemInputs.size(),
                params.itemInputs,
                dimensions,
                i -> GuiUtils.itemSlot(recipe.itemInputs.get(i)),
                GuiUtils::emptyItemSlot
        );

        fluidSlots(
                recipe.fluidInputs.size(),
                params.fluidInputs,
                dimensions,
                i -> GuiUtils.fluidSlot(recipe.fluidInputs.get(i)),
                GuiUtils::emptyFluidSlot
        );

        itemSlots(
                recipe.itemOutputs.size(),
                params.itemOutputs,
                dimensions,
                i -> GuiUtils.itemSlot(recipe.itemOutputs.get(i)),
                GuiUtils::emptyItemSlot
        );

        fluidSlots(
                recipe.fluidOutputs.size(),
                params.fluidOutputs,
                dimensions,
                i -> GuiUtils.fluidSlot(recipe.fluidOutputs.get(i)),
                GuiUtils::emptyFluidSlot
        );

        ProgressBar.Params bar = params.progressBarParams;

        UITexture texture = UITexture.builder()
                .location(bar.getTextureId())
                .imageSize(bar.width(), bar.textureHeight())
                .subAreaXYWH(0, 0, bar.width(), bar.height())
                .build();

        child(texture.asWidget()
                .size(bar.width(), bar.height())
                .left(bar.renderX() - dimensions.minX())
                .top(bar.renderY() - dimensions.minY()));

        coverChildren();
        scheduleResize();
    }

    private void itemSlots(
            int recipePartCount,
            SlotPositions slotPositions,
            MachineCategoryParams.Dimensions dimensions,
            Function<Integer, ItemDisplayWidget> slotFactory,
            Supplier<ItemDisplayWidget> emptySlotSupplier
    ) {
        for (int i = 0; i < slotPositions.size(); i++) {
            ItemDisplayWidget slot;
            if (recipePartCount > i) {
                slot = slotFactory.apply(i);
            } else {
                slot = emptySlotSupplier.get();
            }
            slot.left(slotPositions.getX(i) - dimensions.minX())
                    .top(slotPositions.getY(i) - dimensions.minY());
            child(slot);
        }
    }

    private void fluidSlots(
            int recipePartCount,
            SlotPositions slotPositions,
            MachineCategoryParams.Dimensions dimensions,
            Function<Integer, FluidDisplayWidget> slotFactory,
            Supplier<FluidDisplayWidget> emptySlotSupplier
    ) {
        for (int i = 0; i < slotPositions.size(); i++) {
            FluidDisplayWidget slot;
            if (recipePartCount > i) {
                slot = slotFactory.apply(i);
            } else {
                slot = emptySlotSupplier.get();
            }
            slot.left(slotPositions.getX(i) - dimensions.minX())
                    .top(slotPositions.getY(i) - dimensions.minY());
            child(slot);
        }
    }
}
