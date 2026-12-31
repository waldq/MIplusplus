package dev.waldq.mipp.item.debugjournal.utils;

import aztech.modern_industrialization.machines.MachineBlockEntity;

import dev.waldq.mipp.item.debugjournal.GlobalJournal;
import dev.waldq.mipp.item.debugjournal.JournalEntry;
import dev.waldq.mipp.saveddata.DebugJournalSavedData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record JournalRef(ResourceKey<Level> dimension, long pos, @Nullable JournalEntry entry) {
    public MachineRow toMachineRow() {
        return MachineRow.of(dimension, pos, entry);
    }

    public static boolean areRefsEmpty(ServerLevel level, Player player, UUID journalUUID, boolean allowAllMine) {
        boolean bound = getRefs(level, player, journalUUID, false).isEmpty();
        return allowAllMine ? getRefs(level, player, journalUUID, true).isEmpty() && bound : bound;
    }

    public static List<JournalRef> getRefs(ServerLevel level, Player player, UUID journalUUID, boolean allMine) {
        List<JournalRef> refs = new ArrayList<>();
        List<GlobalPos> dead = new ArrayList<>();

        DebugJournalSavedData data = DebugJournalSavedData.get(level);

        if (allMine) {
            GlobalJournal.JOURNAL.forEach((dim, byPos) -> {
                byPos.forEach((longPos, entry) -> {
                    if (player.getUUID().equals(entry.owner)) {
                        if (entry.isValid) {
                            refs.add(new JournalRef(dim, longPos, entry));
                        } else {
                            enqueueToCleanup(dim, BlockPos.of(longPos));
                        }
                    }
                });
            });
        } else {
            List<GlobalPos> bindings = data.getMachines(journalUUID);

            for (GlobalPos pos : bindings) {
                var machines = GlobalJournal.JOURNAL.get(pos.dimension());
                JournalEntry entry = null;
                if (machines != null) {
                    entry = machines.get(pos.pos().asLong());
                }

                if (entry != null) {
                    if (entry.isValid) {
                        refs.add(new JournalRef(pos.dimension(), pos.pos().asLong(), entry));
                    } else {
                        enqueueToCleanup(pos.dimension(), pos.pos());
                    }
                    continue;
                }

                ServerLevel dimLevel = level.getServer().getLevel(pos.dimension());
                if (dimLevel == null || !dimLevel.isLoaded(pos.pos())) {
                    refs.add(new JournalRef(pos.dimension(), pos.pos().asLong(), entry));
                    continue;
                }
                if (isMachine(dimLevel, pos.pos())) {
                    refs.add(new JournalRef(pos.dimension(), pos.pos().asLong(), entry));
                    continue;
                }
                dead.add(pos);
            }
        }
        for (GlobalPos pos : dead) {
            data.unbind(journalUUID, pos);
        }
        return refs;
    }

    private static boolean isMachine(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MachineBlockEntity;
    }

    private static void enqueueToCleanup(ResourceKey<Level> dim, BlockPos pos) {
        GlobalJournal.GlobalLongChunkPos key = new GlobalJournal.GlobalLongChunkPos(dim, ChunkPos.asLong(pos));
        GlobalJournal.CHUNKS_TO_CLEAN.add(key);
    }
}
