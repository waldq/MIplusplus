package dev.waldq.mipp.mixin.mi.toolbox;

import aztech.modern_industrialization.client.MIKeybinds;
import aztech.modern_industrialization.client.items.armor.ClientKeyHandler;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ClientKeyHandler.class, remap = false)
public abstract class ClientKeyHandlerMixin {

    // handles toggling of the item from toolbox on client
    @WrapOperation(
            method = "onEndTick",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Runnable;run()V"
            ),
            remap = false
    )
    private static void mipp$run(
            Runnable runnable,
            Operation<Void> original,
            Minecraft client,
            @Local(name = "keybind") MIKeybinds.Keybind keybind
    ) {
        if (keybind != MIKeybinds.TOGGLE_3_BY_3 || client.player == null) {
            original.call(runnable);
            return;
        }

        ToolboxUtils.Actions.runWithSwappedHand(
                client.player,
                InteractionHand.MAIN_HAND,
                () -> original.call(runnable)
        );
    }
}
