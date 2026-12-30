package dev.waldq.mipp;

import aztech.modern_industrialization.MIText;
import aztech.modern_industrialization.MITooltips;
import aztech.modern_industrialization.api.energy.EnergyApi;
import dev.technici4n.grandpower.api.ILongEnergyStorage;

import dev.waldq.mipp.blocks.machine.chunkloader.ChunkLoaderBlock;
import dev.waldq.mipp.util.CableTierUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;

import net.swedz.tesseract.neoforge.tooltip.Parser;
import net.swedz.tesseract.neoforge.tooltip.TooltipAttachment;

import java.util.List;
import java.util.Optional;

import static aztech.modern_industrialization.MITooltips.DEFAULT_STYLE;
import static aztech.modern_industrialization.MITooltips.EU_MAXED_PARSER;

public final class MIPPTooltips {

    public static final Parser<String> KEYBIND_PARSER = (key) ->
    {
        if(key.equals("alt"))
        {
            return MIPP.text().binds().keyAlt();
        }
        else if(key.equals("mouse_scroll"))
        {
            return MIPP.text().binds().keyMouseScroll();
        }
        return Parser.KEYBIND.parse(key);
    };

    public static final TooltipAttachment ENERGY_STORED_ITEM = TooltipAttachment.singleLineOptional(
            (stack, item) -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(MIPP.ID),
            (flags, context, stack, item) -> {
                ILongEnergyStorage energyStorage = stack.getCapability(EnergyApi.ITEM);
                if (energyStorage != null) {
                    long capacity = energyStorage.getCapacity();
                    if (capacity > 0) {
                        return Optional.of(MIText.EnergyStored.text(EU_MAXED_PARSER.parse(new MITooltips.NumberWithMax(energyStorage.getAmount(), capacity))).withStyle(DEFAULT_STYLE));
                    }
                }
                return Optional.empty();
            }
    ).noShiftRequired();

    public static final TooltipAttachment CHUNK_LOADER = TooltipAttachment.multilinesOptional(
            BlockItem.class,
            (flags, context, stack, item) -> {
                if (!(item.getBlock() instanceof ChunkLoaderBlock loader)) return Optional.empty();

                var text = MIPP.text().chunkLoader();
                int d = loader.getChunkDiameter();
                return Optional.of(List.of(
                        text.help1(d, d),
                        text.help2(CableTierUtils.CableNumbers.get(loader.getCableTier()).cost())
                ));
            }
    );

    public static final TooltipAttachment PIPE_NETWORK_ANALYZER = TooltipAttachment.multilines(
            MIPPItems.PIPE_NETWORK_ANALYZER,
            List.of(
                    MIPP.text().networkAnalyzer().help1("use"),
                    MIPP.text().networkAnalyzer().help2("sneak", "use"),
                    MIPP.text().networkAnalyzer().help3("sneak", "mouse_scroll"),
                    MIPP.text().networkAnalyzer().help4("sneak", "use")
            )
    );

    public static final TooltipAttachment TOOLBOX = TooltipAttachment.multilines(
            MIPPItems.TOOLBOX,
            List.of(
                    MIPP.text().toolbox().help1("mipp.open_toolbox_inventory"),
                    MIPP.text().toolbox().help2("mipp.open_toolbox_priority_screen"),
                    MIPP.text().toolbox().help3("mipp.open_toolbox_selection_wheel")
            )
    );

    public static void init() {}
}
