package dev.waldq.mipp.client;

import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.item.debugjournal.utils.MachineRow;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClientMachineOverlays {
    public static class Overlay {
        public final BlockPos pos;
        public MachineState state;

        public Overlay(BlockPos pos, MachineState state) {
            this.pos = pos;
            this.state = state;
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof Overlay other && pos.equals(other.pos);
        }

        @Override
        public int hashCode() {
            return pos.hashCode();
        }
    }

    public static volatile Set<Overlay> overlays = Set.of();
    public static volatile ResourceKey<Level> dimension;

    public static boolean addOrRemoveMachine(MachineRow row) {
        if (!row.dimension().equals(dimension)) {
            removeAll();
            dimension = row.dimension();
        }
        Set<Overlay> o = new HashSet<>(overlays);
        Overlay overlay = new Overlay(BlockPos.of(row.pos()), MachineState.values[row.state()]);

        if (o.contains(overlay)) {
            boolean res = o.remove(overlay);
            overlays = o;
            return res;
        }
        boolean res = o.add(overlay);
        overlays = o;
        return res;
    }

    public static boolean addOrRemoveList(List<MachineRow> rows) {
        var level = Minecraft.getInstance().level;
        if (level == null) return false;

        var dim = level.dimension();
        List<Overlay> currentOverlays = rows.stream()
                .filter(row -> row.dimension().equals(dim))
                .map(row ->
                        new Overlay(
                                BlockPos.of(row.pos()),
                                MachineState.values[row.state()]
                        )
                )
                .toList();
        if (currentOverlays.isEmpty()) return false;

        Set<Overlay> o;
        if (dim.equals(dimension)) {
            o = new HashSet<>(overlays);
        } else {
            o = new HashSet<>();
        }


        if (o.containsAll(currentOverlays)) {
            currentOverlays.forEach(o::remove);
        } else {
            currentOverlays.forEach(ov -> {
                o.remove(ov);
                o.add(ov);
            });
        }
        dimension = dim;
        overlays = o;
        return true;
    }

    public static boolean addMachine(Overlay overlay) {
        return overlays.add(overlay);
    }

    public static boolean removeMachine(Overlay overlay) {
        return overlays.remove(overlay);
    }

    public static void removeAll() {
        overlays = Set.of();
    }
}
