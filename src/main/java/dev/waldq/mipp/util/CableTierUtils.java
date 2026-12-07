package dev.waldq.mipp.util;

import aztech.modern_industrialization.MI;
import aztech.modern_industrialization.api.energy.CableTier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import java.util.Map;

public class CableTierUtils {
    public record CableData(long cost, int chunkRadius, int fullChunkAmount, int partialChunkAmount) {}

    public static final Map<CableTier, CableData> CableNumbers = Map.ofEntries(
            Map.entry(CableTier.LV, new CableData(32L, 0, 1, 9)),
            Map.entry(CableTier.MV, new CableData(128L, 1, 9, 25)),
            Map.entry(CableTier.HV, new CableData(512L, 2, 25, 49))
    );

    public static Block casingBlock(CableTier tier) {
        return BuiltInRegistries.BLOCK.get(tier.itemKey == null ? MI.id("basic_machine_hull") : tier.itemKey);
    }
}