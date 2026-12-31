package dev.waldq.mipp.mixin.mi.debugjournal;

import aztech.modern_industrialization.api.energy.CableTierHolder;
import aztech.modern_industrialization.machines.MachineBlockEntity;
import aztech.modern_industrialization.machines.components.CrafterComponent;
import aztech.modern_industrialization.machines.components.UpgradeComponent;
import aztech.modern_industrialization.machines.recipe.MachineRecipe;

import aztech.modern_industrialization.util.Simulation;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.waldq.mipp.item.debugjournal.GlobalJournal;
import dev.waldq.mipp.item.debugjournal.JournalEntry;
import dev.waldq.mipp.item.debugjournal.MachineState;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ChunkPos;

import org.jspecify.annotations.Nullable;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CrafterComponent.class, remap = false)
public abstract class CrafterComponentMixin {
    @Shadow
    @Final
    private CrafterComponent.Behavior behavior;
    @Shadow
    private @Nullable RecipeHolder<MachineRecipe> activeRecipe;
    @Shadow
    private long usedEnergy;
    @Shadow
    private long recipeMaxEu;
    @Shadow
    private boolean matchesMultipleRecipes;
    @Shadow
    private boolean finishedRecipe;

    @Unique
    private MachineBlockEntity mipp$machine;
    @Unique
    private JournalEntry mipp$entry;

    @Unique
    private boolean mipp$triedToStartRecipe;
    @Unique
    private boolean mipp$anyInputsMatch;
    @Unique
    private boolean mipp$anyOutputsMatch;
    @Unique
    private boolean mipp$conditionsMatch;


    @Inject(
            method = "<init>",
            at = @At("RETURN"),
            remap = false
    )
    private void mipp$init(
            MachineBlockEntity blockEntity,
            CrafterComponent.Inventory inventory,
            CrafterComponent.Behavior behavior,
            CallbackInfo ci
    ) {
        mipp$machine = blockEntity;
    }

    @ModifyExpressionValue(
            method = "canStartRecipe",
            at =
            @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/components/CrafterComponent;putItemOutputs(Laztech/modern_industrialization/machines/recipe/MachineRecipe;ZZ)Z"
            ),
            remap = false
    )
    private boolean mipp$putOutputs(boolean original) {
        mipp$anyInputsMatch = true;
        return original;
    }

    @ModifyExpressionValue(
            method = "canStartRecipe",
            at = @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/recipe/MachineRecipe;conditionsMatch(Laztech/modern_industrialization/machines/recipe/condition/MachineProcessCondition$Context;)Z"
            ),
            remap = false
    )
    private boolean mipp$conditionsMatch(boolean original) {
        mipp$anyOutputsMatch = true;
        mipp$conditionsMatch &= original;
        return original;
    }

    @ModifyReturnValue(
            method = "canStartRecipe",
            at = @At("RETURN"),
            remap = false
    )
    private boolean mipp$tryToStartRecipe(boolean original) {
        mipp$triedToStartRecipe = true;
        return original;
    }

    @ModifyReturnValue(
            method = "shouldUpdateActiveRecipe",
            at = @At("RETURN"),
            remap = false
    )
    private boolean mipp$resetFlags(boolean original) {
        if (original) {
            mipp$triedToStartRecipe = false;
            mipp$anyInputsMatch = false;
            mipp$anyOutputsMatch = false;
            mipp$conditionsMatch = true;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "tickRecipe",
            at = @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/recipe/MachineRecipe;conditionsMatch(Laztech/modern_industrialization/machines/recipe/condition/MachineProcessCondition$Context;)Z"
            ),
            remap = false
    )
    private boolean mipp$tickRecipeConditions(boolean original) {
        mipp$conditionsMatch = original;
        return original;
    }


    @ModifyReturnValue(
            method = "tickRecipe",
            at = @At("RETURN"),
            remap = false
    )
    private boolean mipp$processFlags(
            boolean original,
            @Local(name = "isEnabled") boolean isEnabled,
            @Local(name = "recipeStarted") boolean recipeStarted,
            @Local(name = "eu") long eu
    ) {
        var level = mipp$machine.getLevel();
        if (level == null) return original;

        var pos = mipp$machine.getBlockPos();
        long longpos = pos.asLong();
        long currentTick = level.getGameTime();

        JournalEntry entry = mipp$entry;
        if (entry == null || !entry.isValid) {
            var block = mipp$machine.getBlockState().getBlock();
            var byPos = GlobalJournal.JOURNAL.computeIfAbsent(level.dimension(), d -> new Long2ObjectOpenHashMap<>());

            var set = GlobalJournal.CHUNK_BLOCKS.computeIfAbsent(
                    new GlobalJournal.GlobalLongChunkPos(level.dimension(), ChunkPos.asLong(pos)),
                    ck -> new LongOpenHashSet()
            );
            set.add(longpos);
            entry = byPos.get(longpos);
            if (entry == null || !entry.isValid || entry.machine != block) {
                ItemStack upgrades = mipp$machine.components.mapOrDefault(
                        UpgradeComponent.class,
                        UpgradeComponent::getDrop,
                        ItemStack.EMPTY
                );
                entry = new JournalEntry(
                        mipp$machine.placedBy.placerId,
                        block,
                        mipp$machine instanceof CableTierHolder h ? h.getCableTier() : null,
                        false,
                        activeRecipe,
                        upgrades.getItem(),
                        upgrades.getCount(),
                        currentTick
                );
                byPos.put(longpos, entry);
            }
            mipp$entry = entry;
        }

        byte state;
        if (original && !finishedRecipe && (!isEnabled || usedEnergy == 0)) {
            state = MachineState.OVERDRIVING_IDLE.byteOrdinal();
        } else if (original && !finishedRecipe && eu < recipeMaxEu) {
            state = MachineState.LOW_ENERGY.byteOrdinal();
        } else if (recipeStarted && finishedRecipe) {
            state = MachineState.TICK_CRAFTING.byteOrdinal();
        } else if (original) {
            state = MachineState.WORKING.byteOrdinal();
        } else if (!isEnabled) {
            state = MachineState.REDSTONE.byteOrdinal();
        } else if (behavior.consumeEu(1, Simulation.SIMULATE) < 1) {
            state = MachineState.NO_ENERGY.byteOrdinal();
        } else if (matchesMultipleRecipes) {
            state = MachineState.MULTIPLE_RECIPES.byteOrdinal();
        } else if (!mipp$anyInputsMatch && mipp$triedToStartRecipe) {
            state = MachineState.NO_INPUTS.byteOrdinal();
        } else if (!mipp$anyOutputsMatch && mipp$triedToStartRecipe) {
            state = MachineState.OUTPUT_FULL.byteOrdinal();
        } else if (!mipp$conditionsMatch) {
            state = MachineState.CONDITION.byteOrdinal();
        } else {
            state = MachineState.NO_RECIPE.byteOrdinal();
        }

        entry.update(behavior.isOverdriving(), activeRecipe, state, currentTick);
        return original;
    }
}
