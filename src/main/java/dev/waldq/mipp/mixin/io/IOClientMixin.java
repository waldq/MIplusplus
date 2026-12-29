package dev.waldq.mipp.mixin.io;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import dev.wp.industrialization_overdrive.IOClient;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = IOClient.class, remap = false)
public abstract class IOClientMixin {
    @ModifyExpressionValue(
            method = {"lambda$new$6", "lambda$new$7"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack mipp$getMainHandItem(ItemStack stack) {
        return ToolboxUtils.getSelectedStackOrSelf(stack);
    }
}
