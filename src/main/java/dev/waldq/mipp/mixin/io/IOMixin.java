package dev.waldq.mipp.mixin.io;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.wp.industrialization_overdrive.IO;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// man
@Mixin(value = IO.class, remap = false)
public abstract class IOMixin {
    @ModifyExpressionValue(
            method = "setupText",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/data/loading/DatagenModLoader;isRunningDataGen()Z"
            ),
            remap = false
    )
    private static boolean mipp$skipLangDatagen(boolean original) {
        return false;
    }
}
