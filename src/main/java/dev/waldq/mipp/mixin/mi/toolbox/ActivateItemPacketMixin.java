package dev.waldq.mipp.mixin.mi.toolbox;

import aztech.modern_industrialization.network.BasePacket;
import aztech.modern_industrialization.network.armor.ActivateItemPacket;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ActivateItemPacket.class, remap = false)
public abstract class ActivateItemPacketMixin {
    @Shadow
    public abstract EquipmentSlot slot();

    @WrapMethod(
            method = "handle",
            remap = false
    )
    private void mipp$handle(BasePacket.Context ctx, Operation<Void> original) {
        if (slot() != EquipmentSlot.MAINHAND) {
            original.call(ctx);
            return;
        }
        ToolboxUtils.Actions.runWithSwappedHand(
                ctx.getPlayer(),
                InteractionHand.MAIN_HAND,
                () -> original.call(ctx)
        );
    }
}
