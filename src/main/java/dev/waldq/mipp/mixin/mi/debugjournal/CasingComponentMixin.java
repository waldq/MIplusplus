package dev.waldq.mipp.mixin.mi.debugjournal;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.machines.MachineBlockEntity;
import aztech.modern_industrialization.machines.components.CasingComponent;

import dev.waldq.mipp.item.debugjournal.GlobalJournal;
import dev.waldq.mipp.item.debugjournal.JournalEntry;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CasingComponent.class, remap = false)
public abstract class CasingComponentMixin {
    @Shadow
    private CableTier currentTier;

    @Unique
    private void mipp$captureCasingChanged(MachineBlockEntity be) {
        var level = be.getLevel();
        if (level == null || level.isClientSide()) return;

        var byPos = GlobalJournal.JOURNAL.get(level.dimension());
        if (byPos == null || byPos.isEmpty()) return;

        JournalEntry entry = byPos.get(be.getBlockPos().asLong());
        if (entry == null || !entry.isValid) return;

        entry.setCableTier(currentTier);
    }

    @Inject(
            method = "onUse",
            at = @At("RETURN"),
            remap = false
    )
    private void mipp$onCasingChanged(
            MachineBlockEntity be,
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<ItemInteractionResult> cir
    ) {
        if (!cir.getReturnValue().consumesAction()) return;
        mipp$captureCasingChanged(be);
    }

    @Inject(
            method = "setCasingServer",
            at = @At("RETURN"),
            remap = false
    )
    private void mipp$onCasingChanged(
            MachineBlockEntity be,
            ItemStack casing,
            CallbackInfo ci
    ) {
        mipp$captureCasingChanged(be);
    }
}
