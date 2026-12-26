package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class YawPitchHud extends TextHud {

    public YawPitchHud() {
        super("yawpitch", "Yaw / Pitch", "Exact look angles", 776, "Y 180.0  P -90.0");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        return String.format("Y %.1f  P %.1f", client.player.getYaw(), client.player.getPitch());
    }
}
