package dev.waldq.mipp.datagen.client.provider;

import com.google.common.collect.Sets;

import dev.waldq.mipp.*;

import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import net.swedz.tesseract.neoforge.datagen.mi.MIDatagenHooks;
import net.swedz.tesseract.neoforge.lang.LangInstance;
import net.swedz.tesseract.neoforge.registry.holder.ItemHolder;

import java.util.Set;

public final class LanguageDatagenProvider extends LanguageProvider {
    private static final Set<LangInstance<?>> INSTANCES = Sets.newHashSet();

    public static void include(LangInstance<?> instance) {
        INSTANCES.add(instance);
    }

    public LanguageDatagenProvider(GatherDataEvent event) {
        super(event.getGenerator().getPackOutput(), MIPP.ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        for (var instance : INSTANCES) {
            instance.datagen(this);
        }

        for (ItemHolder item : MIPPItems.values()) {
            this.add(item.asItem(), item.identifier().englishName());
        }

//		for(FluidHolder fluid : MIPPFluids.values())
//		{
//			this.add(fluid.block().get(), fluid.identifier().englishName());
//		}

        for (var bind : MIPPKeybinds.Registry.getMappings()) {
            this.add(bind.descriptionId(), bind.englishName());
        }

        MIPPMachines.RecipeTypes.getRecipeTypeNames().forEach((recipeType, englishName) -> {
            this.add("rei_categories.%s.%s".formatted(MIPP.ID, recipeType.getPath()), englishName);
        });

        MIPPTags.translations().forEach(this::add);

        MIDatagenHooks.Client.withLanguageHook(this, MIPP.ID);

        this.add("itemGroup.%s.%s".formatted(MIPP.ID, MIPP.ID), MIPP.NAME);
        this.add(MIPPKeybinds.CATEGORY, MIPP.NAME);
    }
}
