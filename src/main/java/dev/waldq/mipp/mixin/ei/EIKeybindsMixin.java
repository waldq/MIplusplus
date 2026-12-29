package dev.waldq.mipp.mixin.ei;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.item.ItemStack;

import net.swedz.extended_industrialization.EIKeybinds;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EIKeybinds.class, remap = false)
public abstract class EIKeybindsMixin {
    @ModifyExpressionValue(
            method = "lambda$toggleableItemAction$6",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack mipp$getItemBySlot(ItemStack stack) {
        return ToolboxUtils.getSelectedStackOrSelf(stack);
    }
}
