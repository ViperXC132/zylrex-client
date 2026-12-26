package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class DimensionHud extends TextHud {

    public DimensionHud() {
        super("dimension", "Dimension", "Current dimension id", 548, "overworld");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.world == null) return "";
        String id = client.world.getRegistryKey().getValue().toString();
        if (id.startsWith("minecraft:")) id = id.substring(10);
        return id;
    }
}
