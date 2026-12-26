package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class FpsMinMaxHud extends TextHud {

    private static int min = 9999, max = 0;
    private static long windowStart = System.currentTimeMillis();

    public FpsMinMaxHud() {
        super("fpsminmax", "FPS Min/Max", "FPS range over last 5s", 840, "FPS 30-240");
    }

    @Override
    protected String getText(MinecraftClient client) {
        int fps = client.getCurrentFps();
        long now = System.currentTimeMillis();
        if (now - windowStart > 5000) {
            min = fps; max = fps; windowStart = now;
        } else {
            if (fps < min) min = fps;
            if (fps > max) max = fps;
        }
        return "FPS " + min + "-" + max;
    }
}
