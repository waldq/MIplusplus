package dev.waldq.mipp.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LevelRenderer.class, remap = false)
public abstract class LevelRendererMixin {

    // handles MI wrench machine overlay + MI and EI drill outlines
    @WrapOperation(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/ClientHooks;onDrawHighlight(Lnet/minecraft/client/renderer/LevelRenderer;Lnet/minecraft/client/Camera;Lnet/minecraft/world/phys/HitResult;Lnet/minecraft/client/DeltaTracker;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)Z"
            )
    )
    private boolean mipp$onDrawHighlight(
            LevelRenderer renderer,
            Camera camera,
            HitResult hit,
            DeltaTracker deltaTracker,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Operation<Boolean> original
    ) {
        var player = Minecraft.getInstance().player;
        if (player == null || !(hit instanceof BlockHitResult)) {
            return original.call(renderer, camera, hit, deltaTracker, poseStack, bufferSource);
        }
        return ToolboxUtils.Actions.runWithSwappedHandReadOnly(player, InteractionHand.MAIN_HAND,
                () -> original.call(renderer, camera, hit, deltaTracker, poseStack, bufferSource));
    }
}
