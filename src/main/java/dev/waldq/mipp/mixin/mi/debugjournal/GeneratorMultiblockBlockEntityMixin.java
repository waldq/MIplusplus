package dev.waldq.mipp.mixin.mi.debugjournal;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.api.energy.CableTierHolder;
import aztech.modern_industrialization.inventory.ConfigurableFluidStack;
import aztech.modern_industrialization.inventory.ConfigurableItemStack;
import aztech.modern_industrialization.machines.blockentities.multiblocks.GeneratorMultiblockBlockEntity;
import aztech.modern_industrialization.machines.components.EnergyComponent;
import aztech.modern_industrialization.machines.components.FluidItemConsumerComponent;
import aztech.modern_industrialization.machines.multiblocks.HatchBlockEntity;
import aztech.modern_industrialization.machines.multiblocks.ShapeMatcher;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.waldq.mipp.item.debugjournal.GlobalJournal;
import dev.waldq.mipp.item.debugjournal.JournalEntry;
import dev.waldq.mipp.item.debugjournal.MachineState;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = GeneratorMultiblockBlockEntity.class)
public abstract class GeneratorMultiblockBlockEntityMixin {
    @Shadow
    private boolean allowNormalOperation;

    @Unique
    private JournalEntry mipp$entry;

    @Unique
    private boolean mipp$redstoneAllowed;
    @Unique
    private long mipp$remainingCapacity;
    @Unique
    private long mipp$euProduced;
    @Unique
    private CableTier mipp$cableTier;

    @ModifyExpressionValue(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/components/RedstoneControlComponent;doAllowNormalOperation(Laztech/modern_industrialization/machines/MachineBlockEntity;)Z"
            ),
            remap = false
    )
    private boolean mipp$captureRedstone(boolean original) {
        mipp$redstoneAllowed = original;
        return original;
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/components/FluidItemConsumerComponent;getEuProduction(Ljava/util/List;Ljava/util/List;J)J"
            ),
            remap = false
    )
    private long mipp$captureEuProduced(
            FluidItemConsumerComponent instance,
            List<ConfigurableFluidStack> fluidInputs,
            List<ConfigurableItemStack> itemInputs,
            long maxEnergyInsertable,
            Operation<Long> original
    ) {
        mipp$remainingCapacity = maxEnergyInsertable;
        mipp$euProduced = original.call(instance, fluidInputs, itemInputs, maxEnergyInsertable);
        return mipp$euProduced;
    }

    @Inject(
            method = "onRematch",
            at = @At("HEAD"),
            remap = false
    )
    private void mipp$resetCableTier(ShapeMatcher shapeMatcher, CallbackInfo ci) {
        mipp$cableTier = null;
    }

    @WrapOperation(
            method = "onRematch",
            at = @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/multiblocks/HatchBlockEntity;appendEnergyOutputs(Ljava/util/List;)V"
            ),
            remap = false
    )
    private void mipp$captureCableTier(
            HatchBlockEntity instance,
            List<EnergyComponent> list,
            Operation<Void> original
    ) {
        int sizeBefore = list.size();
        original.call(instance, list);
        if (list.size() <= sizeBefore || !(instance instanceof CableTierHolder hatch)) return;
        CableTier tier = hatch.getCableTier();
        if (mipp$cableTier == null || mipp$cableTier.compareTo(tier) < 0) {
            mipp$cableTier = tier;
        }
    }

    @Inject(
            method = "tick",
            at = @At("RETURN"),
            remap = false
    )
    private void mipp$processFlags(CallbackInfo ci) {
        var machine = (GeneratorMultiblockBlockEntity) (Object) this;

        var level = machine.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) return;

        var pos = machine.getBlockPos();
        long longpos = pos.asLong();
        long currentTick = serverLevel.getGameTime();

        JournalEntry entry = mipp$entry;
        if (entry == null || !entry.isValid) {
            var block = machine.getBlockState().getBlock();
            var byPos = GlobalJournal.JOURNAL.computeIfAbsent(serverLevel.dimension(), d -> new Long2ObjectOpenHashMap<>());

            var set = GlobalJournal.CHUNK_BLOCKS.computeIfAbsent(
                    new GlobalJournal.GlobalLongChunkPos(serverLevel.dimension(), ChunkPos.asLong(pos)),
                    ck -> new LongOpenHashSet()
            );
            set.add(longpos);
            entry = byPos.get(pos.asLong());
            if (entry == null || !entry.isValid || entry.machine != block) {
                entry = new JournalEntry(
                        machine.placedBy.placerId,
                        block,
                        mipp$cableTier,
                        currentTick
                );
                byPos.put(longpos, entry);
            }
            mipp$entry = entry;
        }

        entry.setCableTier(mipp$cableTier);

        byte state;
        if (!allowNormalOperation) {
            state = MachineState.INVALID_SHAPE.byteOrdinal();
        } else if (!mipp$redstoneAllowed) {
            state = MachineState.REDSTONE.byteOrdinal();
        } else if (mipp$remainingCapacity == 0) {
            state = MachineState.ENERGY_OUTPUT_FULL.byteOrdinal();
        } else if (mipp$euProduced > 0) {
            state = MachineState.PRODUCING_ENERGY.byteOrdinal();
        } else {
            state = MachineState.NO_INPUTS.byteOrdinal();
        }

        entry.update(false, null, state, currentTick);
    }

}
