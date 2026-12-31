package dev.waldq.mipp.saveddata;

import dev.waldq.mipp.MIPP;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;
import java.util.concurrent.TimeUnit;

public final class DebugJournalSavedData extends SavedData {

    public enum BindingResult {
        BOUND,
        BOUND_AND_REMOVED,
        UNBOUND,
        UNKNOWN
    }

    public static class Bindings {
        private final LinkedHashSet<GlobalPos> machines;
        private long lastAccess;

        private Bindings(LinkedHashSet<GlobalPos> machines, long lastAccess) {
            this.machines = machines;
            this.lastAccess = lastAccess;
        }

        private static Bindings load(CompoundTag tag) {
            LinkedHashSet<GlobalPos> set = new LinkedHashSet<>();
            ListTag list = tag.getList("Machines", Tag.TAG_COMPOUND);
            for (Tag machine : list) {
                GlobalPos.CODEC
                        .parse(NbtOps.INSTANCE, machine)
                        .result().ifPresent(set::add);
            }
            long lastAccess = tag.getLong("LastAccess");
            return new Bindings(set, lastAccess);
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            ListTag list = new ListTag();
            for (var machine : machines) {
                list.add(GlobalPos.CODEC
                        .encodeStart(NbtOps.INSTANCE, machine)
                        .getOrThrow());
            }
            tag.put("Machines", list);
            tag.putLong("LastAccess", lastAccess);
            return tag;
        }

        private void touch() {
            lastAccess = System.currentTimeMillis();
        }
    }

    private final Map<UUID, Bindings> journalBindings = new HashMap<>();

    public static DebugJournalSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(
                        DebugJournalSavedData::new,
                        DebugJournalSavedData::load
                ),
                "mipp_debug_journal"
        );
    }

    public BindingResult bindOrUnbind(UUID journalUUID, GlobalPos pos, int limit) {
        Bindings bindings = journalBindings.computeIfAbsent(
                journalUUID,
                id -> new Bindings(new LinkedHashSet<>(), System.currentTimeMillis())
        );
        if (bindings.machines.isEmpty() || !bindings.machines.contains(pos)) {
            return bind(journalUUID, pos, limit);
        } else {
            return unbind(journalUUID, pos);
        }
    }

    public BindingResult bind(UUID journalUUID, GlobalPos pos, int limit) {
        Bindings bindings = journalBindings.computeIfAbsent(
                journalUUID,
                id -> new Bindings(new LinkedHashSet<>(), System.currentTimeMillis())
        );
        bindings.machines.add(pos);
        boolean removed = false;
        if (bindings.machines.size() > limit) {
            bindings.machines.removeFirst();
            removed = true;
        }
        setDirty();
        bindings.touch();
        return removed ? BindingResult.BOUND_AND_REMOVED : BindingResult.BOUND;
    }

    public BindingResult unbind(UUID journalUUID, GlobalPos pos) {
        Bindings bindings = journalBindings.get(journalUUID);
        if (bindings == null) return BindingResult.UNKNOWN;
        if (bindings.machines.remove(pos)) setDirty();
        bindings.touch();
        return BindingResult.UNBOUND;
    }

    public List<GlobalPos> getMachines(UUID journalUUID) {
        Bindings bindings = journalBindings.get(journalUUID);
        if (bindings == null) return List.of();
        bindings.touch();
        setDirty();
        return List.copyOf(bindings.machines);
    }

    public static DebugJournalSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        DebugJournalSavedData data = new DebugJournalSavedData();
        CompoundTag journalTag = tag.getCompound("Journal");
        boolean changed = false;
        int maxLifeSpan = MIPP.config().debugJournal().maxLifeSpan();
        long currentTime = System.currentTimeMillis();
        for (String key : journalTag.getAllKeys()) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            var bindings = Bindings.load(journalTag.getCompound(key));
            if (maxLifeSpan == 0
                    || currentTime - bindings.lastAccess
                    < TimeUnit.DAYS.toMillis(maxLifeSpan)
            ) {
                data.journalBindings.put(uuid, bindings);
            } else {
                changed = true;
            }
        }
        if (changed) data.setDirty();
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag journalTag = new CompoundTag();
        journalBindings.forEach((uuid, bindings) -> journalTag.put(uuid.toString(), bindings.save()));
        tag.put("Journal", journalTag);
        return tag;
    }
}
