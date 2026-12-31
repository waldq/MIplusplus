package dev.waldq.mipp.item.debugjournal.gui.row;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.drawable.Rectangle;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.viewport.GuiContext;
import brachy.modularui.theme.WidgetTheme;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.MIPPClient;
import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.item.debugjournal.gui.JournalPaletteLoader;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class HistoryBarDrawable implements IDrawable {
    private final Supplier<byte[]> historySupplier;
    private final Supplier<short[]> workTicksSupplier;
    private final boolean left;

    private final Map<MachineState, Integer> statesWithCounts = new HashMap<>();

    public HistoryBarDrawable(
            Supplier<byte[]> historySupplier,
            Supplier<short[]> workTicksSupplier,
            boolean left
    ) {
        this.historySupplier = historySupplier;
        this.workTicksSupplier = workTicksSupplier;
        this.left = left;
    }

    public void tooltip(RichTooltip tooltip) {
        updateStateWithCounts();
        if (statesWithCounts.isEmpty()) return;

        tooltip.addLine(MIPP.text().journal().workTime(sum(workTicksSupplier.get()))); //TODO

        statesWithCounts.entrySet().stream()
                .sorted(Comparator.comparing(
                        entry -> entry.getKey().text().getString(),
                        String.CASE_INSENSITIVE_ORDER
                ))
                .forEach(entry -> {
                    MachineState state = entry.getKey();

                    tooltip.addDrawable(new Rectangle()
                                    .color(JournalPaletteLoader.getColorFor(state))
                                    .asIcon()
                                    .size(8)
                            )
                            .add(Component.literal(" "))
                            .add(state.text())
                            .newLine();

                });
    }

    private void updateStateWithCounts() {
        byte[] history = historySupplier.get();
        short[] workTicks = workTicksSupplier.get();
        if (history.length != workTicks.length) return;

        int n = Math.min(history.length, MIPPClient.config().debugJournal().maxBucketsShown());
        if (n == 0) return;

        int start = history.length - n;

        statesWithCounts.clear();

        for (int i = 0; i < n; i++) {
            MachineState state = MachineState.values[history[start + i]];
            statesWithCounts.merge(state, (int) workTicks[start + i], Integer::sum);
        }
    }

    private Component sum(short[] workTicks) {
        int res = 0;
        for (short bucket : workTicks) {
            res += bucket;
        }
        return Component.literal(String.valueOf(res / 20));
    }

    @Override
    public void draw(GuiContext context, int x, int y, int width, int height, WidgetTheme widgetTheme) {
        byte[] history = historySupplier.get();
        int n = Math.min(history.length, MIPPClient.config().debugJournal().maxBucketsShown());
        if (n == 0) return;

        int start = history.length - n;

        GuiGraphics graphics = context.getGraphics();
        int gap = 1;
        int segmentWidth = (width - (n - 1) * gap) / n;

        if (segmentWidth <= 0) return;

        int drawnWidth = n * segmentWidth + (n - 1) * gap;
        int x0 = x + (left ? 0 : (width - drawnWidth) / 2);

        for (int i = 0; i < n; i++) {
            graphics.fill(
                    x0, y,
                    x0 + segmentWidth, y + height,
                    JournalPaletteLoader.getColorFor(history[start + i])
            );

            x0 += segmentWidth + gap;
        }
    }
}
