package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class TpsHud extends TextHud {

    private static double smoothed = 20.0;

    public TpsHud() {
        super("tps", "TPS", "Estimated ticks per second", 340, "20.0 TPS");
    }

    @Override
    protected String getText(MinecraftClient client) {
        return String.format("%.1f TPS", smoothed);
    }

    public static void onClientTick() {
        smoothed = smoothed * 0.9 + 20.0 * 0.1;
    }

    public static void onLagSpike(double ms) {
        if (ms > 50) {
            double tps = Math.max(1.0, 1000.0 / ms);
            smoothed = smoothed * 0.5 + Math.min(20.0, tps) * 0.5;
        }
    }
}
