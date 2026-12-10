package dev.waldq.mipp.item.gui;

import aztech.modern_industrialization.MI;
import brachy.modularui.drawable.UITexture;

import dev.waldq.mipp.MIPP;

public final class Textures {
    public static final UITexture BACKGROUND_INVERSE = UITexture.builder()
            .location(MIPP.id("textures/gui/base/background_inverse"))
            .imageSize(16, 16)
            .adaptable(4)
            .tiled()
            .name("background_inverse")
            .build();

    public static final UITexture MI_FLUID_SLOT = UITexture.builder()
            .location(MI.id("textures/gui/container/slot_atlas.png"))
            .imageSize(256, 256)
            .subAreaXYWH(18, 0, 18, 18)
            .build();

    private Textures() {}
}
