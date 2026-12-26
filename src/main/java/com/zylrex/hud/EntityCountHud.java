package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class EntityCountHud extends TextHud {

    public EntityCountHud() {
        super("entities", "Entities", "Nearby loaded entities", 452, "Entities 999 (P 16)");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.world == null) return "";
        int total = 0;
        int players = 0;
        for (Entity e : client.world.getEntities()) {
            total++;
            if (e instanceof PlayerEntity) players++;
        }
        return "Entities " + total + " (P " + players + ")";
    }
}
