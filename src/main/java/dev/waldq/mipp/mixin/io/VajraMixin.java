package dev.waldq.mipp.mixin.io;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;
import dev.wp.industrialization_overdrive.item.Vajra;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Vajra.class, remap = false)
public abstract class VajraMixin {
    @ModifyExpressionValue(
            method = "overrideBreakSpeed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack mipp$replaceWithToolboxVajra(ItemStack held) {
        var selected = ToolboxUtils.getSelectedStackOrEmpty(held);
        return selected.getItem() instanceof Vajra ? selected : held;
    }
}
