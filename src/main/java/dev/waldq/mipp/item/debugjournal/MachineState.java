package dev.waldq.mipp.item.debugjournal;

import dev.waldq.mipp.MIPP;
import net.minecraft.network.chat.MutableComponent;

public enum MachineState {
    TICK_CRAFTING       (MIPP.text().journal().state().tickCrafting(),    0xFF80D860),
    WORKING             (MIPP.text().journal().state().working(),         0xFF489C50),
    LOW_ENERGY          (MIPP.text().journal().state().lowEnergy(),       0xFFE2C34F),
    OVERDRIVING_IDLE    (MIPP.text().journal().state().overdrivingIdle(), 0xFF8599AD),
    REDSTONE            (MIPP.text().journal().state().redstone(),        0xFFA63838),
    MULTIPLE_RECIPES    (MIPP.text().journal().state().multipleRecipes(), 0xFFAA7BC1),
    NO_ENERGY           (MIPP.text().journal().state().noEnergy(),        0xFFF06454),
    NO_INPUTS           (MIPP.text().journal().state().inputs(),          0xFF659BCC),
    OUTPUT_FULL         (MIPP.text().journal().state().outputs(),         0xFFD98B42),
    CONDITION           (MIPP.text().journal().state().conditions(),      0xFFB5A16B),
    NO_RECIPE           (MIPP.text().journal().state().noRecipe(),        0xFF9CA3AA),
    INVALID_SHAPE       (MIPP.text().journal().state().invalidShape(),    0xFF556677),

    ENERGY_OUTPUT_FULL  (MIPP.text().journal().state().energyOutput(),    0xFFD98B42),
    PRODUCING_ENERGY    (MIPP.text().journal().state().producingEnergy(), 0xFF489C50),

    NO_DATA             (MIPP.text().journal().state().noData(),          0xFF484E58);

    public static final MachineState[] values = MachineState.values();

    private final MutableComponent text;
    public final int color;

    MachineState(MutableComponent text, int color) {
        this.text = text;
        this.color = color;
    }

    public MutableComponent text() {
        return text;
    }

    public byte byteOrdinal() {
        return (byte) this.ordinal();
    }

    public boolean isWorking() {
        return this == WORKING || this == LOW_ENERGY || this == TICK_CRAFTING;
    }

    public boolean isProblem() {
        return switch (this) {
            case LOW_ENERGY, OVERDRIVING_IDLE, REDSTONE, MULTIPLE_RECIPES, NO_ENERGY, NO_INPUTS, OUTPUT_FULL, CONDITION, NO_RECIPE -> true;
            default -> false;
        };
    }
}
