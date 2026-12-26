package dev.waldq.mipp.mixin.mi.toolbox;

import aztech.modern_industrialization.MIItem;
import aztech.modern_industrialization.pipes.fluid.FluidNetworkNode;
import aztech.modern_industrialization.pipes.item.ItemNetworkNode;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {FluidNetworkNode.class, ItemNetworkNode.class}, remap = false)
public abstract class FluidAndItemNetworkNodeMixin {
    @ModifyExpressionValue(
            method = "addConnection",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private ItemStack mipp$getOffHandCardFromToolbox(ItemStack stack) {
        if (!(stack.getItem() instanceof ToolboxItem)) return stack;
        var selected = ToolboxUtils.getSelectedStackOrEmpty(stack);
        return MIItem.CONFIG_CARD.is(selected) ? selected : stack;
    }
}
