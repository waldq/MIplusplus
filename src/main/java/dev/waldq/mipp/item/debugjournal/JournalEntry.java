package dev.waldq.mipp.item.debugjournal;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.machines.recipe.MachineRecipe;

import dev.waldq.mipp.MIPP;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;

import org.apache.commons.lang3.ArrayUtils;

import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.UUID;

public final class JournalEntry {
    private static final int BUCKET_LENGTH = 600;
    private static final int HISTORY_LENGTH = MIPP.config().debugJournal().historyLength();

    @Nullable
    public final UUID owner;

    public final Block machine;
    private @Nullable CableTier tier;
    private boolean isOverdriving;
    private @Nullable RecipeHolder<MachineRecipe> recipe;
    private Item upgrade;
    private int upgradeCount;

    private byte state = MachineState.NO_DATA.byteOrdinal();
    private final short[] counts = new short[MachineState.values.length];
    private byte curBucketMainState = MachineState.NO_DATA.byteOrdinal();
    private final byte[] history = new byte[HISTORY_LENGTH];
    private byte mainHistoryState = MachineState.NO_DATA.byteOrdinal();
    private final short[] workTicks = new short[HISTORY_LENGTH];
    private int head;
    private long bucketEnd;
    public boolean isValid = true;

    public JournalEntry(
            @Nullable UUID owner,
            Block machine,
            @Nullable CableTier tier,
            boolean isOverdriving,
            @Nullable RecipeHolder<MachineRecipe> recipe,
            Item upgrade,
            int upgradeCount,
            long currentTick
    ) {
        this.owner = owner;
        this.machine = machine;
        this.tier = tier;
        this.isOverdriving = isOverdriving;
        this.recipe = recipe;
        this.upgrade = upgrade;
        this.upgradeCount = upgradeCount;
        this.bucketEnd = currentTick + BUCKET_LENGTH;

        Arrays.fill(history, MachineState.NO_DATA.byteOrdinal());
    }

    public JournalEntry(
            @Nullable UUID owner,
            Block machine,
            @Nullable CableTier tier,
            long currentTick
    ) {
        this(owner, machine, tier, false, null, Items.AIR, 0, currentTick);
    }

    public void update(boolean isOverdriving, RecipeHolder<MachineRecipe> recipe, byte state, long currentTick) {
        if (currentTick >= bucketEnd) {
            long elapsed = (currentTick - bucketEnd) / BUCKET_LENGTH + 1;
            closeBucket();
            int toFill = (int) Math.min(elapsed - 1, HISTORY_LENGTH);
            for (int i = 0; i < toFill; i++) {
                history[head] = MachineState.NO_DATA.byteOrdinal();
                workTicks[head] = 0;
                updateHead();
            }
            bucketEnd += elapsed * BUCKET_LENGTH;
            updateMainHistoryState();
        }
        this.isOverdriving = isOverdriving;
        this.recipe = recipe;
        this.state = state;
        counts[state]++;
        if (counts[state] > counts[curBucketMainState]) curBucketMainState = state;
    }

    private void closeBucket() {
        history[head] = curBucketMainState;
        workTicks[head] = (short) (counts[MachineState.WORKING.ordinal()]
                + counts[MachineState.LOW_ENERGY.ordinal()]
                + counts[MachineState.TICK_CRAFTING.ordinal()]
                + counts[MachineState.PRODUCING_ENERGY.byteOrdinal()]);
        updateHead();
        resetCounts();
        curBucketMainState = MachineState.NO_DATA.byteOrdinal();
    }

    private void updateHead() {
        head = (head + 1) % HISTORY_LENGTH;
    }

    private void resetCounts() {
        Arrays.fill(counts, (short) 0);
    }

    private void updateMainHistoryState() {
        short[] cnts = new short[MachineState.values.length];
        for (var state : history) {
            cnts[state]++;
        }
        short maxCnt = 0;
        byte maxState = MachineState.NO_DATA.byteOrdinal();
        for (byte i = 0; i < cnts.length; i++) {
            if (cnts[i] > maxCnt && i != MachineState.NO_DATA.byteOrdinal()) {
                maxCnt = cnts[i];
                maxState = i;
            }
        }
        mainHistoryState = maxState;
    }

    @Nullable
    public CableTier getCableTier() {
        return tier;
    }

    public void setCableTier(@Nullable CableTier tier) {
        this.tier = tier;
    }

    public boolean isOverdriving() {
        return isOverdriving;
    }

    @Nullable
    public RecipeHolder<MachineRecipe> getRecipe() {
        return recipe;
    }

    public void setRecipe(@Nullable RecipeHolder<MachineRecipe> recipe) {
        this.recipe = recipe;
    }

    public Item getUpgrade() {
        return upgrade;
    }

    public void setUpgrade(Item upgrade) {
        this.upgrade = upgrade;
    }

    public int getUpgradeCount() {
        return upgradeCount;
    }

    public void setUpgradeCount(int upgradeCount) {
        this.upgradeCount = upgradeCount;
    }

    public byte getState() {
        return state;
    }

    public byte[] getHistory() {
        byte[] result = new byte[history.length];
        int tail = history.length - head;

        System.arraycopy(history, head, result, 0, tail);
        System.arraycopy(history, 0, result, tail, head);

        return result;
    }

    public byte getMainHistoryState() {
        return mainHistoryState;
    }

    public short[] getWorkTicks() {
        short[] result = new short[workTicks.length];
        int tail = workTicks.length - head;

        System.arraycopy(workTicks, head, result, 0, tail);
        System.arraycopy(workTicks, 0, result, tail, head);

        return result;
    }
}
