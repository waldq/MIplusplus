package dev.waldq.mipp.item.debugjournal.gui.row.expanded;

import aztech.modern_industrialization.compat.rei.machines.ReiMachineRecipes;
import aztech.modern_industrialization.machines.recipe.MachineRecipe;

import brachy.modularui.api.GuiAxis;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.layout.Flow;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.utils.MachineRow;
import dev.waldq.mipp.item.gui.GuiUtils;
import dev.waldq.mipp.util.CableTierUtils;
import dev.waldq.mipp.util.GeneralUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.function.Consumer;

public class ExpandedInfoWidget extends Flow {
    public ExpandedInfoWidget(MachineRow row) {
        super(GuiAxis.X);
        coverChildrenHeight();
        crossAxisAlignment(Alignment.CrossAxis.START);
        padding(6, 4);
        childPadding(8);

        var exp = MIPP.text().journal().expanded();

        var left = Flow.col()
                .width(180)
                .coverChildrenHeight()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(2);
        var right = Flow.col()
                .expanded()
                .coverChildrenHeight()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(2);


        left.child(Text.comp(
                        exp.position(Component.literal(GeneralUtils.formatBlockPos(row.pos())))
                ).asWidget()
                        .height(18)
                        .textAlign(Alignment.CenterLeft))
                .child(Text.comp(
                        exp.dimension(Component.literal(row.dimension().location().toString()))
                ).asWidget()
                        .height(18))
                .childIf(row.cableTier() != null,
                        () -> Flow.row()
                                .widthRel(1f)
                                .height(18)
                                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                                .childPadding(4)
                                .child(Text.comp(exp.cableTier(row.cableTier().shortEnglishName())).asWidget())
                                .child(GuiUtils.itemIcon(new ItemStack(CableTierUtils.casingBlock(row.cableTier()))))
                )
                .childIf(row.upgradeCount() > 0,
                        () -> Flow.row()
                                .widthRel(1f)
                                .height(18)
                                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                                .childPadding(4)
                                .child(Text.comp(exp.upgrades()).asWidget())
                                .child(GuiUtils.itemIcon(new ItemStack(row.upgrade(), row.upgradeCount())))
                );

        right.child(Text.comp(
                            exp.overdrive(
                                    row.isOverdriving()
                                            ? MIPP.text().general().yes()
                                            : MIPP.text().general().no()
                            )
                        ).asWidget()
                );

        if (row.recipe() != null) addRecipe(right::child, row.recipe());

        child(left);
        child(right);
    }

    private static void addRecipe(Consumer<MachineRecipeWidget> consumer, RecipeHolder<MachineRecipe> holder) {
        var recipe = holder.value();
        for (var params : ReiMachineRecipes.categories.values()) {
            if (params.recipeType == recipe.getType() && params.recipePredicate.test(recipe)) {
                consumer.accept(new MachineRecipeWidget(holder, params, params.calculateDimensions()));
                break;
            }
        }
    }
}
