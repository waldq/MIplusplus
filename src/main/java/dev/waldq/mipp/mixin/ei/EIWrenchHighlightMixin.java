package dev.waldq.mipp.mixin.ei;

import aztech.modern_industrialization.MITags;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = {
        "net.swedz.extended_industrialization.client.ber.chainer.MachineChainerHighlightRenderer",
        "net.swedz.extended_industrialization.client.ber.tesla.TeslaPartRenderer"},
        remap = false
)
public abstract class EIWrenchHighlightMixin {
    @ModifyExpressionValue(
            method = "isHoldingWrench",
            at = {
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"
                    ),
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/player/LocalPlayer;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"
                    )
            },
            remap = false
    )
    private static ItemStack mipp$getHeldWrench(ItemStack stack) {
        if (!(stack.getItem() instanceof ToolboxItem)) return stack;
        ItemStack selected = ToolboxUtils.getSelectedStackOrEmpty(stack);
        return selected.is(MITags.WRENCHES) ? selected : stack;
    }
}
