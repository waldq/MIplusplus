package dev.waldq.mipp.datamaps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.waldq.mipp.util.MIPPCodecs;

import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public record OreMapData(int hexColor, Optional<ResourceLocation> replacement) {
    public static final Codec<OreMapData> CODEC = RecordCodecBuilder.create(i -> i.group(
            MIPPCodecs.COLOR_CODEC.fieldOf("color").forGetter(OreMapData::hexColor),
            ResourceLocation.CODEC.optionalFieldOf("replacement").forGetter(OreMapData::replacement)
    ).apply(i, OreMapData::new));
}
