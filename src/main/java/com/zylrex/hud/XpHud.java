package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class XpHud extends TextHud {

    public XpHud() {
        super("xp", "XP", "Level and progress", 516, "Lv 99  87%");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        int level = client.player.experienceLevel;
        float prog = client.player.experienceProgress * 100f;
        return String.format("Lv %d  %.0f%%", level, prog);
    }
}
