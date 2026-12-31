package dev.waldq.mipp.item.debugjournal;

import com.mojang.serialization.Codec;

import dev.waldq.mipp.MIPP;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

public enum MachineState implements StringRepresentable {
    TICK_CRAFTING       (0xff1FD056,"tick_crafting",      MIPP.text().journal().state().tickCrafting()    ),
    WORKING             (0xff289930,"working",            MIPP.text().journal().state().working()         ),
    LOW_ENERGY          (0xff9ed85b,"low_energy",         MIPP.text().journal().state().lowEnergy()       ),
    OVERDRIVING_IDLE    (0xffe67b0f,"overdriving_idle",   MIPP.text().journal().state().overdriveIdle()   ),
    REDSTONE            (0xff870808,"redstone",           MIPP.text().journal().state().redstone()        ),
    MULTIPLE_RECIPES    (0xffaf60c8,"multiple_recipes",   MIPP.text().journal().state().multipleRecipes() ),
    NO_ENERGY           (0xffcc3824,"no_energy",          MIPP.text().journal().state().noEnergy()        ),
    NO_INPUTS           (0xffce203a,"no_inputs",          MIPP.text().journal().state().inputs()          ),
    OUTPUT_FULL         (0xffdebc01,"output_full",        MIPP.text().journal().state().outputs()         ),
    CONDITION           (0xffd05310,"condition",          MIPP.text().journal().state().conditions()      ),
    NO_RECIPE           (0xff9Ca3aa,"no_recipe",          MIPP.text().journal().state().noRecipe()        ),
    INVALID_SHAPE       (0xffca0a87,"invalid_shape",      MIPP.text().journal().state().invalidShape()    ),
    ENERGY_OUTPUT_FULL  (0xffd99842,"energy_output_full", MIPP.text().journal().state().energyOutput()    ),
    PRODUCING_ENERGY    (0xff10b56c,"producing_energy",   MIPP.text().journal().state().producingEnergy() ),
    NO_DATA             (0xff5f616b,"no_data",            MIPP.text().journal().state().noData()          );

    public static final MachineState[] values = MachineState.values();

    public static final Codec<MachineState> CODEC = StringRepresentable.fromValues(MachineState::values);

    public final int color;
    public final String id;
    private final MutableComponent text;

    MachineState(int color, String id, MutableComponent text) {
        this.color = color;
        this.id = id;
        this.text = text;
    }

    public MutableComponent text() {
        return text;
    }

    public byte byteOrdinal() {
        return (byte) this.ordinal();
    }

    public boolean isWorking() {
        return this == TICK_CRAFTING || this == WORKING || this == LOW_ENERGY || this == PRODUCING_ENERGY;
    }

    public boolean isProblem() {
        return switch (this) {
            case LOW_ENERGY, OVERDRIVING_IDLE, REDSTONE, MULTIPLE_RECIPES, NO_ENERGY,
                 NO_INPUTS, OUTPUT_FULL, CONDITION, NO_RECIPE, INVALID_SHAPE, ENERGY_OUTPUT_FULL -> true;
            default -> false;
        };
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
