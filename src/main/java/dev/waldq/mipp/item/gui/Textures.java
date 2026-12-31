package dev.waldq.mipp.item.gui;

import aztech.modern_industrialization.MI;

import brachy.modularui.drawable.UITexture;

public final class Textures {
    public static final UITexture MI_FLUID_SLOT = UITexture.builder()
            .location(MI.id("textures/gui/container/slot_atlas.png"))
            .imageSize(256, 256)
            .subAreaXYWH(18, 0, 18, 18)
            .build();

    private Textures() {}
}
