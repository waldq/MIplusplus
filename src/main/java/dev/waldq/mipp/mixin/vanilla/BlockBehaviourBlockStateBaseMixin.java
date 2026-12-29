package dev.waldq.mipp.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = BlockBehaviour.BlockStateBase.class, remap = false)
public abstract class BlockBehaviourBlockStateBaseMixin {
    @WrapMethod(
            method = "getDestroyProgress",
            remap = false
    )
    private float mipp$getDestroyProgress(Player player, BlockGetter level, BlockPos pos, Operation<Float> original) {
        return ToolboxUtils.Actions.runWithSwappedHandReadOnly(
                player, InteractionHand.MAIN_HAND, () -> original.call(player, level, pos)
        );
    }
}
