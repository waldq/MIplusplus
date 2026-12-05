package dev.waldq.mipp.item.debugjournal.utils.session;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.item.debugjournal.utils.JournalRef;
import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;
import java.util.function.Predicate;

public enum FilterMode implements ITextHolder {
    NONE     (ref -> true, MIPP.text().journal().filterMode().all(), 0),
    WORKING  (ref -> state(ref).isWorking(), MIPP.text().journal().filterMode().working(), 1),
    PROBLEMS (ref -> state(ref).isProblem(), MIPP.text().journal().filterMode().problems(), 2),
    ENERGY   (ref -> {
        MachineState state = state(ref);
        return state == MachineState.LOW_ENERGY || state == MachineState.NO_ENERGY;
    }, MIPP.text().journal().filterMode().energy(), 3),
    NO_DATA  (ref -> state(ref) == MachineState.NO_DATA, MIPP.text().journal().filterMode().noData(), 4);

    static MachineState state(JournalRef ref) {
        return ref.entry() == null ? MachineState.NO_DATA : MachineState.values[ref.entry().getState()];
    }

    public static final FilterMode[] values = FilterMode.values();

    public final Predicate<JournalRef> predicate;
    public final MutableComponent text;
    public final int id;

    public MutableComponent text() {
        return text;
    }

    public static FilterMode getById(int id) {
        return Arrays.stream(values).filter(m -> m.id == id).findFirst().orElse(FilterMode.NONE);
    }

    FilterMode(Predicate<JournalRef> predicate, MutableComponent text, int id) {
        this.predicate = predicate;
        this.text = text;
        this.id = id;
    }
}
