package dev.waldq.mipp.mixin.ei;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.item.ItemStack;

import net.swedz.extended_industrialization.item.machineconfig.MachineConfigCardItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MachineConfigCardItem.class, remap = false)
public abstract class MachineConfigCardItemMixin {
    @ModifyExpressionValue(
            method = "onPlaceMachineWithConfig",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack ItemStack(ItemStack stack) {
        return ToolboxUtils.getSelectedStackOrSelf(stack);
    }
}
