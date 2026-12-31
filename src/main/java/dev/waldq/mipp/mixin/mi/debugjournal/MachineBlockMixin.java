package dev.waldq.mipp.mixin.mi.debugjournal;

import aztech.modern_industrialization.machines.MachineBlock;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.waldq.mipp.item.debugjournal.GlobalJournal;
import dev.waldq.mipp.item.debugjournal.JournalEntry;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = MachineBlock.class, remap = false)
public abstract class MachineBlockMixin {
    @ModifyExpressionValue(
            method = "onRemove",
            at = @At(
                    value = "INVOKE",
                    target = "Laztech/modern_industrialization/machines/MachineBlockEntity;dropExtra()Ljava/util/List;"
            ),
            remap = false
    )
    private List<ItemStack> mipp$dropExtra(
            List<ItemStack> original,
            @Local(name = "world") Level world,
            @Local(name = "pos") BlockPos pos
    ) {
        if (world instanceof ServerLevel level) {
            long longPos = pos.asLong();
            var map = GlobalJournal.JOURNAL.get(level.dimension());
            if (map != null) {
                JournalEntry entry = map.remove(longPos);
                if (entry != null) entry.isValid = false;
                if (map.isEmpty()) GlobalJournal.JOURNAL.remove(level.dimension());
            }

            var key = new GlobalJournal.GlobalLongChunkPos(
                    level.dimension(), ChunkPos.asLong(pos));
            LongOpenHashSet chunk = GlobalJournal.CHUNK_BLOCKS.get(key);
            if (chunk != null) {
                chunk.remove(longPos);
                if (chunk.isEmpty()) GlobalJournal.CHUNK_BLOCKS.remove(key);
            }
        }
        return original;
    }
}
