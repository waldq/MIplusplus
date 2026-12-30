package dev.waldq.mipp.mixin.ei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;

import net.swedz.extended_industrialization.network.packet.ToggleToggleableItemPacket;

import net.swedz.tesseract.neoforge.packet.PacketContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ToggleToggleableItemPacket.class, remap = false)
public abstract class ToggleToggleableItemPacketMixin {
    @Shadow
    public abstract EquipmentSlot slot();

    @WrapMethod(method = "handle", remap = false)
    private void mipp$handle(PacketContext context, Operation<Void> original) {
        if (slot() != EquipmentSlot.MAINHAND) {
            original.call(context);
            return;
        }
        ToolboxUtils.Actions.runWithSwappedHand(
                context.getPlayer(),
                InteractionHand.MAIN_HAND,
                () -> original.call(context)
        );
    }
}
