package dev.waldq.mipp;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.machines.recipe.MachineRecipeType;

import com.google.common.collect.Maps;

import dev.waldq.mipp.blocks.machine.blockentity.ElectricChunkLoaderBlockEntity;
import dev.waldq.mipp.blocks.machine.chunkloader.ChunkLoaderBlock;

import net.minecraft.resources.ResourceLocation;

import net.swedz.tesseract.neoforge.compat.mi.hook.context.listener.MachineRecipeTypesMIHookContext;
import net.swedz.tesseract.neoforge.compat.mi.hook.context.listener.SingleBlockSpecialMachinesMIHookContext;

import java.util.Map;
import java.util.function.Function;

public final class MIPPMachines {
    public static final class RecipeTypes {
        private static final Map<MachineRecipeType, String> RECIPE_TYPE_NAMES = Maps.newHashMap();

        public static Map<MachineRecipeType, String> getRecipeTypeNames() {
            return RECIPE_TYPE_NAMES;
        }

        private static MachineRecipeType create(
                MachineRecipeTypesMIHookContext hook,
                String englishName,
                String id,
                Function<ResourceLocation, MachineRecipeType> creator
        ) {
            MachineRecipeType recipeType = hook.create(id, creator);
            RECIPE_TYPE_NAMES.put(recipeType, englishName);
            return recipeType;
        }

        private static MachineRecipeType create(
                MachineRecipeTypesMIHookContext hook,
                String englishName,
                String id
        ) {
            return create(hook, englishName, id, MachineRecipeType::new);
        }

    }

    public static void singleBlockSpecial(SingleBlockSpecialMachinesMIHookContext hook) {
        for (CableTier tier : new CableTier[]{CableTier.LV, CableTier.MV, CableTier.HV}) {
            hook.builder(
                            "%s_chunk_loader".formatted(tier.name),
                            "%s Chunk Loader".formatted(tier.shortEnglishName),
                            (bep) -> new ElectricChunkLoaderBlockEntity(bep, MIPP.id("%s_chunk_loader".formatted(tier.name)), tier))
                    .creator(((ctor, properties) -> new ChunkLoaderBlock(ctor, properties, tier)))
                    .builtinModel(tier.casing, "chunk_loader", (model) -> model.top(true).side(true).front(true).active(false).outputTextureDefault())
                    .registrator(ElectricChunkLoaderBlockEntity::registerEnergyApi)
                    .registerMachine();
        }
    }
}
