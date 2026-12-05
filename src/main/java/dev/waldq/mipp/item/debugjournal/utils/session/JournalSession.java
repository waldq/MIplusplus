package dev.waldq.mipp.item.debugjournal.utils.session;

import aztech.modern_industrialization.machines.MachineBlockEntity;
import dev.waldq.mipp.item.component.DebugJournalPreferences;
import dev.waldq.mipp.item.debugjournal.GlobalJournal;
import dev.waldq.mipp.item.debugjournal.JournalEntry;
import dev.waldq.mipp.item.debugjournal.utils.JournalRef;
import dev.waldq.mipp.item.debugjournal.utils.MachineRow;
import dev.waldq.mipp.saveddata.DebugJournalSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.*;

public final class JournalSession {
    private final Player player;
    private final UUID journalUUID;
    private final boolean allowAllMine;

    private FilterMode filterMode;
    private GroupMode groupMode;
    private SortMode sortMode;
    private boolean selectAllMine = false;
    private boolean dirty;
    private long lastUpdated;
    private boolean paused;

    private List<JournalRef> refs;

    public JournalSession(Player player, UUID journalUUID, DebugJournalPreferences preferences, boolean allowAllMine) {
        this.player = player;
        this.journalUUID = journalUUID;
        this.allowAllMine = allowAllMine;

        filterMode = FilterMode.NONE;
        groupMode = GroupMode.NONE;
        sortMode = SortMode.NONE;
        dirty = true;
        lastUpdated = player.level().getGameTime();
        paused = false;
        refs = List.of();

        if (preferences != null) {
            filterMode = preferences.filterMode();
            groupMode = preferences.groupMode();
            sortMode = preferences.sortMode();
            selectAllMine = preferences.allMine() & allowAllMine;
        }
    }

    public DebugJournalPreferences toPreferences() {
        return new DebugJournalPreferences(filterMode, groupMode, sortMode, selectAllMine);
    }

    public List<MachineRow> getRows() {
        if (!(player instanceof ServerPlayer serverPlayer)) return List.of();
        var level = serverPlayer.serverLevel();

        if (!paused && (dirty || level.getGameTime() - lastUpdated >= 200)) update(level);
        return refs.stream()
                .filter(filterMode.predicate)
                .sorted(sortMode.comparator)
                .map(JournalRef::toMachineRow)
                .toList();
    }

    private void update(ServerLevel level) {
        refs = JournalRef.getRefs(level, player, journalUUID, allowAllMine & selectAllMine);
        lastUpdated = level.getGameTime();
        dirty = false;
    }

    public FilterMode getFilterMode() {
        return filterMode;
    }

    public void setFilterMode(FilterMode filterMode) {
        this.filterMode = filterMode;
    }

    public GroupMode getGroupMode() {
        return groupMode;
    }

    public void setGroupMode(GroupMode groupMode) {
        this.groupMode = groupMode;
    }

    public SortMode getSortMode() {
        return sortMode;
    }

    public void setSortMode(SortMode sortMode) {
        this.sortMode = sortMode;
    }

    public boolean isSelectAllMine() {
        return selectAllMine;
    }

    public void setSelectAllMine(boolean selectAllMine) {
        this.selectAllMine = selectAllMine;
        dirty = true;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
        if (!paused) dirty = true;
    }
}
