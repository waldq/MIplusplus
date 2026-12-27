package dev.waldq.mipp.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ServerPlayerGameMode.class, remap = false)
public abstract class ServerPlayerGameModeMixin {
    @Shadow
    @Final
    protected ServerPlayer player;

    @WrapMethod(
            method = "useItem",
            remap = false
    )
    private InteractionResult mipp$useItem(
            ServerPlayer player,
            Level level,
            ItemStack stack,
            InteractionHand hand,
            Operation<InteractionResult> original,
            @Share("replaced") LocalBooleanRef replaced,
            @Share("menuChangeSender") LocalRef<Runnable> menuChangeSender
    ) {
        if (stack != player.getItemInHand(hand)) return original.call(player, level, stack, hand);

        try {
            return ToolboxUtils.Actions.runWithSwappedHand(
                    player,
                    hand,
                    () -> { // by the time it is called, the item in the hand will be substituted if possible
                        var actual = player.getItemInHand(hand);
                        replaced.set(actual != stack);
                        return original.call(player, level, actual, hand);
                    }
            );
        } finally {
            var sender = menuChangeSender.get();
            if (sender != null) sender.run();
        }
    }

    @WrapOperation(
            method = "useItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/InventoryMenu;sendAllDataToRemote()V"
            ),
            remap = false
    )
    private void mipp$sync(
            InventoryMenu instance,
            Operation<Void> original,
            @Share("replaced") LocalBooleanRef replaced,
            @Share("menuChangeSender") LocalRef<Runnable> menuChangeSender
    ) {
        if (replaced.get()) {
            menuChangeSender.set(() -> original.call(instance));
        } else {
            original.call(instance);
        }
    }

    @WrapMethod(
            method = "useItemOn",
            remap = false
    )
    private InteractionResult mipp$useItemOn(
            ServerPlayer player,
            Level level,
            ItemStack stack,
            InteractionHand hand,
            BlockHitResult hit,
            Operation<InteractionResult> original
    ) {
        if (stack != player.getItemInHand(hand)) return original.call(player, level, stack, hand, hit);
        // by the time it is called, the item in the hand will be substituted if possible
        return ToolboxUtils.Actions.runWithBothHandsSwapped(player, hand,
                () -> original.call(player, level, player.getItemInHand(hand), hand, hit));
    }

    @WrapMethod(
            method = "destroyBlock",
            remap = false
    )
    private boolean mipp$destroyBlock(BlockPos pos, Operation<Boolean> original) {
        return ToolboxUtils.Actions.runWithSwappedHand(player, InteractionHand.MAIN_HAND, () -> original.call(pos));
    }
}
