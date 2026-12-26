package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class SessionTimeHud extends TextHud {

    private static long sessionStart = System.currentTimeMillis();

    public SessionTimeHud() {
        super("session", "Session", "Time since world join", 596, "Session 99:59:59");
    }

    public static void reset() {
        sessionStart = System.currentTimeMillis();
    }

    @Override
    protected String getText(MinecraftClient client) {
        long sec = (System.currentTimeMillis() - sessionStart) / 1000;
        long h = sec / 3600;
        long m = (sec % 3600) / 60;
        long s = sec % 60;
        return String.format("Session %d:%02d:%02d", h, m, s);
    }
}
