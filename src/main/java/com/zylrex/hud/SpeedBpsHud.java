package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class SpeedBpsHud extends TextHud {

    public SpeedBpsHud() {
        super("bps", "BPS", "Horizontal blocks per second", 824, "9.99 BPS");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        Vec3d v = client.player.getVelocity();
        double bps = Math.sqrt(v.x * v.x + v.z * v.z) * 20.0;
        return String.format("%.2f BPS", bps);
    }
}
