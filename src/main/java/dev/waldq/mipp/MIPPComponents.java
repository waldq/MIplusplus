package dev.waldq.mipp;

import com.mojang.serialization.Codec;

import dev.waldq.mipp.item.component.BlockTracker;
import dev.waldq.mipp.item.component.DebugJournalPreferences;
import dev.waldq.mipp.item.component.ToolboxPriorities;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;
import java.util.function.Supplier;

public final class MIPPComponents {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MIPP.ID);

    // for compass
    public static final Supplier<DataComponentType<BlockTracker>> BLOCK_TRACKER =
            create("chunk_tracker", BlockTracker.CODEC, BlockTracker.STREAM_CODEC);

    // for spinning during prospector scanning
    public static final Supplier<DataComponentType<Boolean>> IS_SCANNING =
            create("is_scanning", Codec.BOOL, ByteBufCodecs.BOOL);

    public static final Supplier<DataComponentType<UUID>> UUID =
            create("uuid", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    public static final Supplier<DataComponentType<DebugJournalPreferences>> JOURNAL_PREFERENCES =
            create("journal_preferences", DebugJournalPreferences.CODEC, DebugJournalPreferences.STREAM_CODEC);

    public static final Supplier<DataComponentType<Integer>> TOOLBOX_SELECTED_SLOT =
            create("toolbox_selected_slot", Codec.intRange(0, ToolboxUtils.TOTAL_SLOTS - 1), ByteBufCodecs.INT);

    public static final Supplier<DataComponentType<ToolboxPriorities>> TOOLBOX_PRIORITIES =
            create("toolbox_priorities", ToolboxPriorities.CODEC, ToolboxPriorities.STREAM_CODEC);

    public static final Supplier<DataComponentType<Boolean>> BAR_HIDDEN =
            create("bar_hidden", Codec.BOOL, ByteBufCodecs.BOOL);

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> create(
            String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec
    ) {
        return COMPONENTS.registerComponentType(
                name,
                builder -> builder.persistent(codec).networkSynchronized(streamCodec).cacheEncoding());
    }

    public static void init(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    private MIPPComponents() {}
}
