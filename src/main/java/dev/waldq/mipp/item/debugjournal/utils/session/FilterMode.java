package dev.waldq.mipp.item.debugjournal.utils.session;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.item.debugjournal.utils.JournalRef;
import net.minecraft.network.chat.MutableComponent;

import java.util.function.Predicate;

public enum FilterMode implements ITextHolder {
    NONE     (ref -> true, MIPP.text().journal().filterMode().all()),
    WORKING  (ref -> state(ref).isWorking(), MIPP.text().journal().filterMode().working()),
    PROBLEMS (ref -> state(ref).isProblem(), MIPP.text().journal().filterMode().problems()),
    ENERGY   (ref -> {
        MachineState state = state(ref);
        return state == MachineState.LOW_ENERGY || state == MachineState.NO_ENERGY;
    }, MIPP.text().journal().filterMode().energy()),
    NO_DATA  (ref -> state(ref) == MachineState.NO_DATA, MIPP.text().journal().filterMode().noData());

    static MachineState state(JournalRef ref) {
        return ref.entry() == null ? MachineState.NO_DATA : MachineState.values[ref.entry().getState()];
    }

    public static final FilterMode[] values = FilterMode.values();

    public final Predicate<JournalRef> predicate;
    public final MutableComponent text;

    public MutableComponent text() {
        return text;
    }

    FilterMode(Predicate<JournalRef> predicate, MutableComponent text) {
        this.predicate = predicate;
        this.text = text;
    }
}
