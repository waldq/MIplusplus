package dev.waldq.mipp.item.debugjournal.utils.session;

import aztech.modern_industrialization.api.energy.CableTier;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.Rectangle;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.layout.Flow;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.debugjournal.MachineState;
import dev.waldq.mipp.item.debugjournal.gui.JournalPaletteLoader;
import dev.waldq.mipp.item.debugjournal.utils.MachineRow;
import dev.waldq.mipp.item.gui.GuiUtils;
import dev.waldq.mipp.util.CableTierUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;

public enum GroupMode implements ITextHolder {
    NONE       (row -> Boolean.TRUE,  MIPP.text().journal().groupMode().none(),      0),
    DIMENSION  (MachineRow::dimension,            MIPP.text().journal().groupMode().dimension(), 1),
    STATE      (MachineRow::getMainHistoryState,  MIPP.text().journal().groupMode().state(),     2),
    BLOCK      (MachineRow::machine,              MIPP.text().journal().groupMode().block(),     3),
    CABLETIER  (MachineRow::getOptionalCableTier, MIPP.text().journal().groupMode().cableTier(), 4);

    public static final GroupMode[] values = GroupMode.values();

    public final Function<MachineRow, ?> function;
    public final MutableComponent text;
    public final int id;

    public MutableComponent text() {
        return text;
    }

    public static GroupMode getById(int id) {
        return Arrays.stream(values).filter(m -> m.id == id).findFirst().orElse(GroupMode.NONE);
    }

    public Widget<Flow> createGroupHeader(Object key) {
        return switch (this) {
            case DIMENSION -> {
                if (key instanceof ResourceKey<?> dimension) {
                    // datamap maybe later TODO
                    if (dimension.equals(Level.OVERWORLD)) {
                        yield GuiUtils.namedItemLikeWidget(Blocks.GRASS_BLOCK, Component.literal(Level.OVERWORLD.location().toString()));
                    } else if (dimension.equals(Level.NETHER)) {
                        yield GuiUtils.namedItemLikeWidget(Blocks.NETHERRACK, Component.literal(Level.NETHER.location().toString()));
                    } else if (dimension.equals(Level.END)) {
                        yield GuiUtils.namedItemLikeWidget(Blocks.END_STONE, Component.literal(Level.END.location().toString()));
                    }
                }
                yield Flow.row().child(Text.comp(Component.literal(String.valueOf(key))).asWidget());
            }
            case STATE -> {
                var state = (MachineState) key;
                    yield Flow.row()
                            .sizeRel(1f)
                            .childPadding(4)
                            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                            .padding(4, 0, 0, 0)
                            .child(new Rectangle().color(JournalPaletteLoader.getColorFor(state)).asWidget().size(8))
                            .child(Text.dynamic(state::text).asWidget());
            }
            case BLOCK -> {
                var block = (Block) key;
                yield GuiUtils.namedItemLikeWidget(block, block.getName());
            }
            case CABLETIER -> {
                var optional = (Optional<?>) key;
                var tier = (CableTier) optional.orElse(null);
                if (tier != null) {
                    yield GuiUtils.namedItemLikeWidget(CableTierUtils.casingBlock(tier), tier.shortEnglishName());
                } else {
                    yield GuiUtils.namedItemLikeWidget(Blocks.AIR, MIPP.text().general().other());
                }
            }
            default -> throw new IllegalArgumentException("GroupMode cannot have a header for " + this.name());
        };
    }

    GroupMode(Function<MachineRow, ?> function, MutableComponent text, int id) {
        this.function = function;
        this.text = text;
        this.id = id;
    }
}
