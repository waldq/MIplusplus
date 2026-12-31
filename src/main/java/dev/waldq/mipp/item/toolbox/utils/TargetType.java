package dev.waldq.mipp.item.toolbox.utils;

import aztech.modern_industrialization.machines.MachineBlockEntity;
import aztech.modern_industrialization.pipes.impl.PipeBlock;
import aztech.modern_industrialization.pipes.impl.PipeBlockEntity;
import aztech.modern_industrialization.pipes.impl.PipeVoxelShape;

import com.mojang.serialization.Codec;

import dev.waldq.mipp.MIPP;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import net.swedz.tesseract.neoforge.helper.CodecHelper;

public enum TargetType {
    BLOCK           (MIPP.text().toolbox().targets().block()),
    MACHINE         (MIPP.text().toolbox().targets().machine()),
    PIPE_CONNECTION (MIPP.text().toolbox().targets().pipeConnection()),
    PIPE_CENTER     (MIPP.text().toolbox().targets().pipeCenter()),
    ;

    public final Component text;

    TargetType(Component text) {
        this.text = text;
    }

    public static final TargetType[] VALUES = values();
    public static final Codec<TargetType> CODEC = CodecHelper.forLowercaseEnum(TargetType.class);
    public static final StreamCodec<ByteBuf, TargetType> STREAM_CODEC = CodecHelper.forLowercaseEnumStream(TargetType.class);

    public static TargetType getTypeFor(Level level, BlockHitResult hitResult) {
        var pos = hitResult.getBlockPos();
        var be = level.getBlockEntity(pos);

        if (be instanceof PipeBlockEntity) {
            PipeVoxelShape pipeHitPart = PipeBlock.getHitPart(level, pos, hitResult);
            if (pipeHitPart != null) {
                return pipeHitPart.direction == null ? PIPE_CENTER : PIPE_CONNECTION;
            }
        }

        return be instanceof MachineBlockEntity ? MACHINE : BLOCK;
    }
}
