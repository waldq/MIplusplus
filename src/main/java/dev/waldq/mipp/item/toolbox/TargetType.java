package dev.waldq.mipp.item.toolbox;

import aztech.modern_industrialization.machines.MachineBlockEntity;
import aztech.modern_industrialization.pipes.impl.PipeBlock;
import aztech.modern_industrialization.pipes.impl.PipeBlockEntity;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import net.swedz.tesseract.neoforge.helper.CodecHelper;

public enum TargetType {
    BLOCK,
    MACHINE,
    PIPE_CONNECTION,
    PIPE_CENTER,;

    public static final TargetType[]                     VALUES       = values();
    public static final Codec<TargetType>                CODEC        = CodecHelper.forLowercaseEnum(TargetType.class);
    public static final StreamCodec<ByteBuf, TargetType> STREAM_CODEC = CodecHelper.forLowercaseEnumStream(TargetType.class);

    public static TargetType getTypeFor(Level level, BlockHitResult hitResult) {
        var pos = hitResult.getBlockPos();
        var be = level.getBlockEntity(pos);

        if (be instanceof PipeBlockEntity) {
            var pipeHitPart = PipeBlock.getHitPart(level, pos, hitResult);
            if (pipeHitPart != null) {
                return pipeHitPart.direction == null ? PIPE_CENTER : PIPE_CONNECTION;
            }
        }

        return be instanceof MachineBlockEntity ? MACHINE : BLOCK;
    }
}
