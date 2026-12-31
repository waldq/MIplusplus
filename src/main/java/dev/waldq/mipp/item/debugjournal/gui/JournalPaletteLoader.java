package dev.waldq.mipp.item.debugjournal.gui;

import com.google.gson.JsonParser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.util.MIPPCodecs;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public class JournalPaletteLoader extends SimplePreparableReloadListener<Map<MachineState, Integer>> {
    private static final ResourceLocation FILE = MIPP.id("journal_palette.json");
    private static Map<MachineState, Integer> PALETTE = Map.of();

    public JournalPaletteLoader() {}

    public static int getColorFor(MachineState state) {
        return PALETTE.getOrDefault(state, state.color);
    }

    public static int getColorFor(byte state) {
        return PALETTE.getOrDefault(MachineState.values[state], MachineState.values[state].color);
    }

    @Override
    protected Map<MachineState, Integer> prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        try (var reader = resourceManager.openAsReader(FILE)) {
            return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).result().orElseThrow();
        } catch (Exception e) {
            MIPP.LOGGER.warn("Failed to load {}", FILE, e);
            return Map.of();
        }
    }

    @Override
    protected void apply(Map<MachineState, Integer> map, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        PALETTE = map;
    }

    private static final Codec<Map<MachineState, Integer>> CODEC = Codec.unboundedMap(
            MachineState.CODEC,
            MIPPCodecs.COLOR_CODEC
    );
}
