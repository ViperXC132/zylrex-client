package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class HealthHud extends TextHud {

    public HealthHud() {
        super("health", "Health", "Health and absorption", 484, "20.0 +4.0");
    }

    @Override
    protected String getText(MinecraftClient client) {
        PlayerEntity p = client.player;
        if (p == null) return "";
        float hp = p.getHealth();
        float abs = p.getAbsorptionAmount();
        if (abs > 0) return String.format("HP %.1f +%.1f", hp, abs);
        return String.format("HP %.1f", hp);
    }
}
