package dev.waldq.mipp.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.waldq.mipp.item.toolbox.utils.TargetType;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record ToolboxPriorities(Map<TargetType, List<ResourceLocation>> priorities) {
    private static final StreamCodec<ByteBuf, Map<TargetType, List<ResourceLocation>>> MAP_STREAM_CODEC = ByteBufCodecs.map(
            size -> new EnumMap<>(TargetType.class),
            TargetType.STREAM_CODEC,
            ResourceLocation.STREAM_CODEC
                    .apply(ByteBufCodecs.list())
                    .map(List::copyOf, list -> list),
            TargetType.VALUES.length
    );

    public static final Codec<ToolboxPriorities> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(
                    TargetType.CODEC,
                    ResourceLocation.CODEC.listOf()
            ).optionalFieldOf("priorities", Map.of()).forGetter(ToolboxPriorities::priorities)
    ).apply(instance, ToolboxPriorities::new));

    public static final StreamCodec<ByteBuf, ToolboxPriorities> STREAM_CODEC = MAP_STREAM_CODEC.map(
            ToolboxPriorities::new, ToolboxPriorities::priorities
    );
}
