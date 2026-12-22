package dev.waldq.mipp.mixin.mi.toolbox;

import aztech.modern_industrialization.MIItem;
import aztech.modern_industrialization.MITags;
import aztech.modern_industrialization.client.machines.multiblocks.MultiblockMachineBER;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.ToolboxUtils;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MultiblockMachineBER.class, remap = false)
public class MultiblockMachineBERMixin {
    @ModifyExpressionValue(
            method = "isHoldingWrench",
            at = {
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"
                    ),
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/player/Player;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"
                    )
            },
            remap = false
    )
    private static ItemStack mipp$getHeldWrench(ItemStack stack) {
        if (!(stack.getItem() instanceof ToolboxItem)) return stack;
        var selected = ToolboxUtils.getSelectedStackOrEmpty(stack);
        return selected.is(MITags.WRENCHES) ? selected : stack;
    }
}
