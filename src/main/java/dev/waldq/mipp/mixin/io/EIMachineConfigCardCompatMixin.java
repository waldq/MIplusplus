package dev.waldq.mipp.mixin.io;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.waldq.mipp.item.toolbox.ToolboxUtils;
import dev.wp.industrialization_overdrive.compat.EIMachineConfigCardCompat;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EIMachineConfigCardCompat.class, remap = false)
public class EIMachineConfigCardCompatMixin {
    @ModifyExpressionValue(
            method = "heldCard",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack mipp$getItemInHand(ItemStack stack) {
        return ToolboxUtils.getSelectedStackOrSelf(stack);
    }
}
