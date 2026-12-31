package dev.waldq.mipp.blocks.machine.chunkloader;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.machines.MachineBlock;
import aztech.modern_industrialization.machines.MachineBlockEntity;

import dev.waldq.mipp.blocks.machine.component.ChunkLoaderComponent;
import dev.waldq.mipp.saveddata.ChunkLoaderSavedData;
import dev.waldq.mipp.util.CableTierUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

public class ChunkLoaderBlock extends MachineBlock {
    private final CableTier cableTier;
    private final int chunkRadius;

    public ChunkLoaderBlock(
            BiFunction<BlockPos, BlockState, MachineBlockEntity> factory,
            BlockBehaviour.Properties properties,
            CableTier cableTier
    ) {
        super(factory, properties);
        this.cableTier = cableTier;
        this.chunkRadius = CableTierUtils.CableNumbers.get(cableTier).chunkRadius();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            if (level instanceof ServerLevel serverLevel) {
                ChunkLoaderComponent.setChunks(serverLevel, pos, chunkRadius, false);
                ChunkLoaderSavedData.get(serverLevel).removeLoader(serverLevel, pos);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    public int getChunksAmount() {
        return CableTierUtils.CableNumbers.get(cableTier).fullChunkAmount();
    }

    public int getChunkDiameter() {
        return 2 * chunkRadius + 1;
    }

    public CableTier getCableTier() {
        return cableTier;
    }
}