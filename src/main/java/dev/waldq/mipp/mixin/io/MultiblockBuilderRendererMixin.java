package dev.waldq.mipp.mixin.io;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import dev.wp.industrialization_overdrive.client.MultiblockBuilderRenderer;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = MultiblockBuilderRenderer.class, remap = false)
public abstract class MultiblockBuilderRendererMixin {

    // handles multiblock builder render with the buidler from toolbox
    @ModifyVariable(
            method = "heldBuilder",
            at = @At(value = "STORE"),
            name = "hand",
            remap = false
    )
    private static ItemStack mipp$hand(ItemStack hand) {
        if (!(hand.getItem() instanceof ToolboxItem)) return hand;
        return ToolboxUtils.getSelectedStackOrSelf(hand);
    }
}
