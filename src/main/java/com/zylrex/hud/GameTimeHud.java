package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class GameTimeHud extends TextHud {

    public GameTimeHud() {
        super("gametime", "Game Time", "In-world clock (day cycle)", 388, "12:34");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.world == null) return "";
        long time = client.world.getTimeOfDay() % 24000;
        long hours = (time / 1000 + 6) % 24;
        long minutes = (time % 1000) * 60 / 1000;
        return String.format("%02d:%02d", hours, minutes);
    }
}
