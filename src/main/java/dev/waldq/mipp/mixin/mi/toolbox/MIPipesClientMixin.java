package dev.waldq.mipp.mixin.mi.toolbox;

import aztech.modern_industrialization.client.pipes.MIPipesClient;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MIPipesClient.class, remap = false)
public abstract class MIPipesClientMixin {
    @ModifyExpressionValue(
            method = "lambda$setupClient$2",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack mipp$getItemInHand(ItemStack stack) {
        return ToolboxUtils.getSelectedStackOrSelf(stack);
    }
}
