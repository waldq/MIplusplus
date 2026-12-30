package dev.waldq.mipp.item.debugjournal.utils.session;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.utils.JournalRef;

import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;
import java.util.Comparator;

public enum SortMode implements ITextHolder {
    NONE((a, b) -> 0, MIPP.text().journal().sortMode().none(), 0),
    PROBLEM_FIRST(Comparator.comparingInt(SortMode::problemOrder), MIPP.text().journal().sortMode().problemsFirst(), 1);

    private static int problemOrder(JournalRef ref) {
        if (ref.entry() == null) return 2;
        return FilterMode.state(ref).isProblem() ? 0 : 1;
    }

    public static final SortMode[] values = SortMode.values();

    public final Comparator<JournalRef> comparator;
    public final MutableComponent text;
    public final int id;

    public MutableComponent text() {
        return text;
    }

    public static SortMode getById(int id) {
        return Arrays.stream(values).filter(m -> m.id == id).findFirst().orElse(SortMode.NONE);
    }

    SortMode(Comparator<JournalRef> comparator, MutableComponent text, int id) {
        this.comparator = comparator;
        this.text = text;
        this.id = id;
    }
}
