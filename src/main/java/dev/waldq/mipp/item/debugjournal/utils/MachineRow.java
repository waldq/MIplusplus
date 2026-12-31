package dev.waldq.mipp.item.debugjournal.utils;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.machines.recipe.MachineRecipe;

import dev.waldq.mipp.item.debugjournal.JournalEntry;
import dev.waldq.mipp.item.debugjournal.MachineState;

import io.netty.buffer.ByteBuf;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

public record MachineRow(
        ResourceKey<Level> dimension,
        long pos,
        Block machine,
        @Nullable CableTier cableTier,
        boolean isOverdriving,
        @Nullable RecipeHolder<MachineRecipe> recipe,
        Item upgrade,
        int upgradeCount,
        byte state,
        byte[] history,
        byte mainHistoryState,
        short[] workTicks
) {
    public MachineState getMainHistoryState() {
        return MachineState.values[mainHistoryState];
    }

    public Optional<CableTier> getOptionalCableTier() {
        return Optional.ofNullable(cableTier);
    }

    public static MachineRow unavailable(ResourceKey<Level> dimension, long pos) {
        return new MachineRow(
                dimension,
                pos,
                Blocks.AIR,
                null,
                false,
                null,
                Items.AIR,
                0,
                MachineState.NO_DATA.byteOrdinal(),
                new byte[0],
                MachineState.NO_DATA.byteOrdinal(),
                new short[0]
        );
    }

    public static MachineRow of(ResourceKey<Level> dimension, long pos, JournalEntry entry) {
        if (entry == null) return unavailable(dimension, pos);
        return new MachineRow(
                dimension,
                pos,
                entry.machine,
                entry.getCableTier(),
                entry.isOverdriving(),
                entry.getRecipe(),
                entry.getUpgrade(),
                entry.getUpgradeCount(),
                entry.getState(),
                entry.getHistory(),
                entry.getMainHistoryState(),
                entry.getWorkTicks()
        );
    }

    private static final StreamCodec<ByteBuf, CableTier> CABLE_TIER_STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(
            name -> name.isBlank() ? null : CableTier.getTier(name),
            tier -> tier == null ? "" : tier.toString()
    );

    private static final StreamCodec<ByteBuf, short[]> SHORT_ARRAY_STREAM_CODEC = StreamCodec.of(
            (buf, arr) -> {
                ByteBufCodecs.VAR_INT.encode(buf, arr.length);
                for (var i : arr) ByteBufCodecs.SHORT.encode(buf, i);
            },
            buf -> {
                short[] arr = new short[ByteBufCodecs.VAR_INT.decode(buf)];
                for (int i = 0; i < arr.length; i++) arr[i] = ByteBufCodecs.SHORT.decode(buf);
                return arr;
            }
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, MachineRow> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, MachineRow>() {
        @Override
        public MachineRow decode(RegistryFriendlyByteBuf buf) {
            ResourceKey<Level> dimension = ResourceKey.streamCodec(Registries.DIMENSION).decode(buf);
            long pos                     = ByteBufCodecs.VAR_LONG.decode(buf);
            Block block                  = ByteBufCodecs.idMapper(BuiltInRegistries.BLOCK).decode(buf);
            CableTier tier               = CABLE_TIER_STREAM_CODEC.decode(buf);
            boolean isOverdriving        = ByteBufCodecs.BOOL.decode(buf);
            boolean hasRecipe            = ByteBufCodecs.BOOL.decode(buf);
            RecipeHolder<MachineRecipe> machineRecipe;
            if (hasRecipe) {
                RecipeHolder<?> holder = RecipeHolder.STREAM_CODEC.decode(buf);
                machineRecipe = holder.value() instanceof MachineRecipe r
                        ? new RecipeHolder<MachineRecipe>(holder.id(), r) : null;
            } else {
                machineRecipe = null;
            }
            Item upgrade          = ByteBufCodecs.idMapper(BuiltInRegistries.ITEM).decode(buf);
            int upgradeCount      = ByteBufCodecs.VAR_INT.decode(buf);
            byte state            = ByteBufCodecs.BYTE.decode(buf);
            byte[] history        = ByteBufCodecs.BYTE_ARRAY.decode(buf);
            byte mainHistoryState = ByteBufCodecs.BYTE.decode(buf);
            short[] workTicks     = SHORT_ARRAY_STREAM_CODEC.decode(buf);

            return new MachineRow(
                    dimension,
                    pos,
                    block,
                    tier,
                    isOverdriving,
                    machineRecipe,
                    upgrade,
                    upgradeCount,
                    state,
                    history,
                    mainHistoryState,
                    workTicks
            );
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, MachineRow row) {
            ResourceKey.streamCodec(Registries.DIMENSION).encode(buf, row.dimension);
            ByteBufCodecs.VAR_LONG.encode(buf, row.pos);
            ByteBufCodecs.idMapper(BuiltInRegistries.BLOCK).encode(buf, row.machine);
            CABLE_TIER_STREAM_CODEC.encode(buf, row.cableTier);
            ByteBufCodecs.BOOL.encode(buf, row.isOverdriving);
            ByteBufCodecs.BOOL.encode(buf, row.recipe != null);
            if (row.recipe != null) {
                RecipeHolder.STREAM_CODEC.encode(buf, row.recipe);
            }
            ByteBufCodecs.idMapper(BuiltInRegistries.ITEM).encode(buf, row.upgrade);
            ByteBufCodecs.VAR_INT.encode(buf, row.upgradeCount);
            ByteBufCodecs.BYTE.encode(buf, row.state);
            ByteBufCodecs.BYTE_ARRAY.encode(buf, row.history);
            ByteBufCodecs.BYTE.encode(buf, row.mainHistoryState);
            SHORT_ARRAY_STREAM_CODEC.encode(buf, row.workTicks);
        }
    };

    public boolean partialEquals(Object o) {
        if (!(o instanceof MachineRow that)) return false;
        return dimension.equals(that.dimension)
                && pos == that.pos
                && Objects.equals(cableTier, that.cableTier)
                && isOverdriving == that.isOverdriving
                && Objects.equals(recipe, that.recipe)
                && upgrade.equals(that.upgrade)
                && upgradeCount == that.upgradeCount;
    }

    @Override
    public byte[] history() {
        return history.clone();
    }

    @Override
    public short[] workTicks() {
        return workTicks.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof MachineRow that)) return false;
        return partialEquals(that)
                && machine.equals(that.machine)
                && state == that.state
                && Arrays.equals(history, that.history)
                && mainHistoryState == that.mainHistoryState
                && Arrays.equals(workTicks, that.workTicks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dimension, pos, machine, cableTier, isOverdriving, recipe, upgrade, upgradeCount, state, Arrays.hashCode(history), mainHistoryState, Arrays.hashCode(workTicks));
    }
}
