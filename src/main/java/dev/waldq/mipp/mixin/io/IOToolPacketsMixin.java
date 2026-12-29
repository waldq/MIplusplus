package dev.waldq.mipp.mixin.io;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.InteractionHand;

import net.swedz.tesseract.neoforge.packet.PacketContext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = {
        "dev.wp.industrialization_overdrive.network.packet.ModifyMultiblockBuilderModePacket",
        "dev.wp.industrialization_overdrive.network.packet.ModifyVajraSpeedPacket"},
        remap = false
)
public abstract class IOToolPacketsMixin {
    @WrapMethod(method = "handle", remap = false)
    private void mipp$handle(PacketContext ctx, Operation<Void> original) {
        ToolboxUtils.Actions.runWithSwappedHand(
                ctx.getPlayer(),
                InteractionHand.MAIN_HAND,
                () -> original.call(ctx)
        );
    }
}
