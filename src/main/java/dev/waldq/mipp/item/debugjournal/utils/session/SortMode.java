package dev.waldq.mipp.item.debugjournal.utils.session;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.utils.JournalRef;
import net.minecraft.network.chat.MutableComponent;

import java.util.Comparator;

public enum SortMode implements ITextHolder {
    NONE((a, b) -> 0, MIPP.text().journal().sortMode().none()),
    PROBLEM_FIRST(Comparator.comparingInt(SortMode::problemOrder), MIPP.text().journal().sortMode().problemsFirst());

    private static int problemOrder(JournalRef ref) {
        if (ref.entry() == null) return 2;
        return FilterMode.state(ref).isProblem() ? 0 : 1;
    }

    public static final SortMode[] values = SortMode.values();

    public final Comparator<JournalRef> comparator;
    public final MutableComponent text;

    public MutableComponent text() {
        return text;
    }

    SortMode(Comparator<JournalRef> comparator, MutableComponent text) {
        this.comparator = comparator;
        this.text = text;
    }
}
