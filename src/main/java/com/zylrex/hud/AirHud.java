package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class AirHud extends TextHud {

    public AirHud() {
        super("air", "Air", "Breath bubbles remaining", 792, "Air 300");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        int air = client.player.getAir();
        int max = client.player.getMaxAir();
        if (air >= max) return "";
        return "Air " + air + "/" + max;
    }
}
