package dev.waldq.mipp.mixin;

import net.neoforged.fml.loading.FMLEnvironment;

import net.swedz.tesseract.neoforge.compat.ModLoadedHelper;
import net.swedz.tesseract.neoforge.conditionalmixins.SimpleConditionalMixinPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MIPPMixinPlugin extends SimpleConditionalMixinPlugin {
    private static final String PACKAGE = "dev.waldq.mipp.mixin.";
    private static final Map<String, String> MODS = new HashMap<>();

    static {
        MODS.put("ei.", "extended_industrialization");
        MODS.put("io.", "industrialization_overdrive");
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        for (var entry : MODS.entrySet()) {
            if (mixinClassName.startsWith(PACKAGE + entry.getKey())) {
                return ModLoadedHelper.isLoaded(entry.getValue());
            }
        }
        return true;
    }

    @Override
    public List<String> getMixins() {
        if (!FMLEnvironment.production
                && Boolean.getBoolean("mipp.datagen")
                && ModLoadedHelper.isLoaded("industrialization_overdrive")) {
            return List.of("io.IOMixin");
        }
        return null;
    }
}
