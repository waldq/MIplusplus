package dev.waldq.mipp.mixin.vanilla;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.ToolboxUtils;

import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = ServerPlayerGameMode.class, remap = false)
public class ServerPlayerGameModeMixin {
    @ModifyArg(
            method = "destroyBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;playerDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/item/ItemStack;)V"
            ),
            remap = false
    )
    private ItemStack mipp$useSelectedToolForDrops(ItemStack tool) {
        if (!(tool.getItem() instanceof ToolboxItem)) return tool;
        var selected = ToolboxUtils.getSelectedStackOrEmpty(tool);
        return selected.isEmpty() ? tool : selected;
    }
}
