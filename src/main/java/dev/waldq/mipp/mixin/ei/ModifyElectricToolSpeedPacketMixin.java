package dev.waldq.mipp.mixin.ei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.InteractionHand;

import net.swedz.extended_industrialization.network.packet.ModifyElectricToolSpeedPacket;

import net.swedz.tesseract.neoforge.packet.PacketContext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ModifyElectricToolSpeedPacket.class, remap = false)
public abstract class ModifyElectricToolSpeedPacketMixin {
    @WrapMethod(method = "handle", remap = false)
    private void mipp$handle(PacketContext context, Operation<Void> original) {
        ToolboxUtils.Actions.runWithSwappedHand(
                context.getPlayer(),
                InteractionHand.MAIN_HAND,
                () -> original.call(context)
        );
    }
}
