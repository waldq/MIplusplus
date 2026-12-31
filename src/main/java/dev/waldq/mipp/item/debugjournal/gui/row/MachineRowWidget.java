package dev.waldq.mipp.item.debugjournal.gui.row;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.client.ClientMachineOverlays;
import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.item.debugjournal.gui.JournalPaletteLoader;
import dev.waldq.mipp.item.debugjournal.gui.row.expanded.ExpandedInfoWidget;
import dev.waldq.mipp.item.debugjournal.utils.MachineRow;
import dev.waldq.mipp.item.gui.GuiUtils;
import dev.waldq.mipp.item.gui.widgets.ClearableParentWidget;

import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class MachineRowWidget extends ParentWidget<MachineRowWidget> {
    private static final int SIZE = 20;

    private final Flow content;
    private final Widget<Flow> rowCompact;
    private final ClearableParentWidget rowExpandedWidget;
    private MachineRow expandedRow;

    private final Consumer<Boolean> expandedConsumer;

    public MachineRowWidget(Supplier<MachineRow> rowSupplier, Consumer<Boolean> expandedConsumer) {
        this.expandedConsumer = expandedConsumer;

        widthRel(1f).coverChildrenHeight();

        content = Flow.col()
                .widthRel(1f)
                .coverChildrenHeight();

        child(content);

        rowExpandedWidget = new ClearableParentWidget()
                .widthRel(1f)
                .height(0);

        rowCompact = createMachineRow(rowSupplier)
                .widthRel(1f)
                .height(SIZE);

        content.child(rowCompact);
        content.child(rowExpandedWidget);
        onUpdateListener(widget -> {
            if (expandedRow == null) return;
            MachineRow row = rowSupplier.get();
            if (row == null || !row.partialEquals(expandedRow)) {
                showExpanded(row);
            }
        });
    }

    private Widget<Flow> createMachineRow(Supplier<MachineRow> rowSupplier) {
        ItemDrawable item = new ItemDrawable();
        IDrawable icon = (ctx, x, y, w, h, theme) -> {
            MachineRow r = rowSupplier.get();
            if (r != null) item.item(r.machine()).draw(ctx, x, y, w, h, theme);
        };
        IDrawable stateSquare = (ctx, x, y, w, h, theme) -> {
            MachineRow r = rowSupplier.get();
            if (r != null) ctx.getGraphics().fill(x, y, x + w, y + h, JournalPaletteLoader.getColorFor(r.state()));
        };
        HistoryBarDrawable history = new HistoryBarDrawable(
                () -> {
                    MachineRow r = rowSupplier.get();
                    return r == null ? new byte[0] : r.history();
                },
                () -> {
                    MachineRow r = rowSupplier.get();
                    return r == null ? new short[0] : r.workTicks();
                },
                true
        );

        return Flow.row()
                .setEnabledIf(w -> rowSupplier.get() != null)
                .child(new ButtonWidget<>()
                        .widthRelOffset(1f, -SIZE).height(SIZE)
                        .child(
                                Flow.row()
                                        .sizeRel(1f)
                                        .childPadding(4)
                                        .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                                        .padding(4, 0, 0, 0)
                                        .child(GuiUtils.namedItemLikeWidget(
                                                icon,
                                                Text.dynamic(() -> {
                                                    MachineRow r = rowSupplier.get();
                                                    return r == null ? Component.empty() : r.machine().getName();
                                                }),
                                                16
                                        ).width(160))
                                        .child(GuiUtils.namedItemLikeWidget(
                                                        stateSquare,
                                                        Text.dynamic(() -> {
                                                            MachineRow r = rowSupplier.get();
                                                            return r == null ? Component.empty() : MachineState.values[r.state()].text();
                                                        }),
                                                        8, 16
                                                ).width(102)
                                        )
                                        .child(history
                                                .asWidget()
                                                .expanded()
                                                .height(8)
                                                .tooltipAutoUpdate(true)
                                                .tooltipDynamic(history::tooltip)
                                        )

                        )
                        .onMousePressed((ctx, btn) -> {
                            showExpanded(expandedRow == null ? rowSupplier.get() : null);
                            return true;
                        })
                )
                .child(new ButtonWidget<>()
                        .size(SIZE)
                        .overlay(GuiTextures.VISIBLE)
                        .onMousePressed((context, button) -> {
                            MachineRow row = rowSupplier.get();
                            if (row == null) return false;
                            return ClientMachineOverlays.addOrRemoveMachine(row);
                        })
                        .tooltip(r -> r.addLine(MIPP.text().journal().highlights().highlight())));
    }

    private void showExpanded(MachineRow row) {
        rowExpandedWidget.clear();
        boolean wasExpanded = expandedRow != null;
        expandedRow = row;
        if (row == null) {
            rowExpandedWidget.coverChildrenHeight(-1).height(0);
        } else {
            rowExpandedWidget.child(new ExpandedInfoWidget(row).widthRel(1f));
            rowExpandedWidget.coverChildrenHeight();
        }

        if (wasExpanded == (row == null)) {
            expandedConsumer.accept(row != null);
        }
    }

    public void closeExpanded() {
        if (expandedRow != null) showExpanded(null);
    }
}
