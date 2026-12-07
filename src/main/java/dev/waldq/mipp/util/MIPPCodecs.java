package dev.waldq.mipp.util;

import com.mojang.serialization.Codec;

public final class MIPPCodecs {
    public static final Codec<Integer> COLOR_CODEC = Codec.STRING.xmap(
            hex -> (int) Long.parseLong(hex.startsWith("0x")
                    ? hex.substring(2)
                    : (hex.startsWith("#") ? hex.substring(1) : hex), 16),
            color -> String.format("%08X", color)
    );

    private MIPPCodecs() {}
}
