package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class HungerHud extends TextHud {

    public HungerHud() {
        super("hunger", "Hunger", "Food and saturation", 500, "Food 20 (5.0)");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        int food = client.player.getHungerManager().getFoodLevel();
        float sat = client.player.getHungerManager().getSaturationLevel();
        return String.format("Food %d (%.1f)", food, sat);
    }
}
