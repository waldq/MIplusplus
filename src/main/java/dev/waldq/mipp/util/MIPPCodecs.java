package dev.waldq.mipp.util;

import com.mojang.serialization.Codec;

public final class MIPPCodecs {
    public static final Codec<Integer> COLOR_CODEC = Codec.STRING.xmap(
            hex -> {
                String value = hex.startsWith("0x")
                        ? hex.substring(2) : hex.startsWith("#")
                        ? hex.substring(1) : hex;
                int color = (int) Long.parseLong(value, 16);
                return value.length() == 6 ? color | 0xFF000000 : color;
            },
            color -> String.format("%08X", color)
    );

    private MIPPCodecs() {}
}
