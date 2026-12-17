package dev.waldq.mipp.mixin.vanilla;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.ToolboxUtils;

import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = ItemInHandRenderer.class, remap = false)
public class ItemInHandRendererMixin {
    @ModifyArg(
            method = "renderItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"
            ),
            remap = false
    )
    private ItemStack mipp$renderSelectedTool(ItemStack stack) {
        if (!(stack.getItem() instanceof ToolboxItem)) return stack;
        var selected = ToolboxUtils.getSelectedStackOrEmpty(stack);
        return selected.isEmpty() ? stack : selected;
    }
}
