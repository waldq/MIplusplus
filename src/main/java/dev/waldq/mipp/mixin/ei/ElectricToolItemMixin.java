package dev.waldq.mipp.mixin.ei;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.swedz.extended_industrialization.item.ElectricToolItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ElectricToolItem.class, remap = false)
public class ElectricToolItemMixin {
    @ModifyReturnValue(
            method = "overrideOtherStackedOnMe",
            at = @At(
                    value = "RETURN"
            ),
            remap = false
    )
    private boolean mipp$overrideOtherStackedOnMe(
            boolean original,
            @Local(name = "stack") ItemStack stack,
            @Local(name = "slot") Slot slot
    ) {
        if (original) slot.set(stack);
        return original;
    }
}
