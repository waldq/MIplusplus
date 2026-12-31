package dev.waldq.mipp.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.waldq.mipp.item.debugjournal.utils.session.FilterMode;
import dev.waldq.mipp.item.debugjournal.utils.session.GroupMode;
import dev.waldq.mipp.item.debugjournal.utils.session.SortMode;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DebugJournalPreferences(
        FilterMode filterMode,
        GroupMode groupMode,
        SortMode sortMode,
        boolean allMine
) {
    public DebugJournalPreferences(byte filterMode, byte groupMode, byte sortMode, boolean allMine) {
        this(
                FilterMode.values[filterMode],
                GroupMode.values[groupMode],
                SortMode.values[sortMode],
                allMine
        );
    }

    public static final Codec<DebugJournalPreferences> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.INT.optionalFieldOf("filterModeId", FilterMode.NONE.id).forGetter(p -> p.filterMode.id),
                    Codec.INT.optionalFieldOf("groupModeId", GroupMode.NONE.id).forGetter(p -> p.groupMode.id),
                    Codec.INT.optionalFieldOf("sortModeId", SortMode.NONE.id).forGetter(p -> p.sortMode.id),
                    Codec.BOOL.optionalFieldOf("allMine", false).forGetter(DebugJournalPreferences::allMine)
            ).apply(
                    instance,
                    (fm, gm, sm, allMine) -> new DebugJournalPreferences(
                            FilterMode.getById(fm),
                            GroupMode.getById(gm),
                            SortMode.getById(sm),
                            allMine
                    ))
    );

    public static final StreamCodec<ByteBuf, DebugJournalPreferences> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, p -> (byte) p.filterMode.ordinal(),
            ByteBufCodecs.BYTE, p -> (byte) p.groupMode.ordinal(),
            ByteBufCodecs.BYTE, p -> (byte) p.sortMode.ordinal(),
            ByteBufCodecs.BOOL, p -> p.allMine,
            DebugJournalPreferences::new
    );
}
