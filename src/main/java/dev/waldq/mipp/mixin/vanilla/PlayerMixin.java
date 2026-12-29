package dev.waldq.mipp.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin {
    @WrapOperation(
            method = "attack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"
            ),
            remap = false
    )
    private Item mipp$getAttackDamageBonus(ItemStack stack, Operation<Item> original) {
        return original.call(ToolboxUtils.getSelectedStackOrSelf(stack));
    }
}
