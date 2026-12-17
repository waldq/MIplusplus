package dev.waldq.mipp.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.ToolboxUtils;

import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ItemInHandRenderer.class, remap = false)
public class ItemInHandRendererMixin {
    @WrapOperation(
            method = "renderItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"
            ),
            remap = false
    )
    private void mipp$renderSelectedTool(
            ItemRenderer instance,
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext context,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Level level,
            int combinedLight,
            int combinedOverlay,
            int seed,
            Operation<Void> original
    ) {
        var rendered = stack;
        if (stack.getItem() instanceof ToolboxItem &&
                (context.firstPerson()
                        || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                        || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
        ) {
            var slot = stack.get(MIPPComponents.TOOLBOX_SELECTED_SLOT);
            if (slot != null && slot >= 0 && slot < ToolboxUtils.TOTAL_SLOTS) {
                var contents = stack.get(DataComponents.CONTAINER);
                if (contents != null) {
                    var selected = contents.getStackInSlot(slot);
                    if (!selected.isEmpty()) {
                        rendered = selected;
                    }
                }
            }
        }
        original.call(instance, entity, rendered, context, leftHand, poseStack, bufferSource, level, combinedLight, combinedOverlay, seed);
    }
}
