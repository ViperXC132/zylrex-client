package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class PlayerCountHud extends TextHud {

    public PlayerCountHud() {
        super("playercount", "Player Count", "Players on tab list", 532, "Players 99");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.getNetworkHandler() == null) return "";
        int n = client.getNetworkHandler().getPlayerList().size();
        return "Players " + n;
    }
}
