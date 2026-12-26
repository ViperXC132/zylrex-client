package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class DayHud extends TextHud {

    public DayHud() {
        super("day", "Day", "World day number", 404, "Day 9999");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.world == null) return "";
        long day = client.world.getTimeOfDay() / 24000L;
        return "Day " + day;
    }
}
