package dev.waldq.mipp.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = MultiPlayerGameMode.class, remap = false)
public abstract class MultiPlayerGameModeMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapMethod(
            method = "destroyBlock",
            remap = false
    )
    private boolean mipp$destroyBlock(BlockPos pos, Operation<Boolean> original) {
        return minecraft.player == null
                ? original.call(pos)
                : ToolboxUtils.Actions.runWithSwappedHand(
                        minecraft.player,
                        InteractionHand.MAIN_HAND,
                        () -> original.call(pos)
                );
    }

    @WrapMethod(
            method = "performUseItemOn",
            remap = false
    )
    private InteractionResult mipp$performUseItemOn(
            LocalPlayer player,
            InteractionHand hand,
            BlockHitResult hit,
            Operation<InteractionResult> original
    ) {
        return ToolboxUtils.Actions.runWithBothHandsSwapped(player, hand, () -> original.call(player, hand, hit));
    }

    @WrapMethod(
            method = "useItem",
            remap = false
    )
    private InteractionResult mipp$useItem(
            Player player,
            InteractionHand hand,
            Operation<InteractionResult> original
    ) {
        return ToolboxUtils.Actions.runWithSwappedHand(player, hand, () -> original.call(player, hand));
    }

}
