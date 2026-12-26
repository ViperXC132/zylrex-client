package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class RealTimeHud extends TextHud {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public RealTimeHud() {
        super("realtime", "Real Time", "System clock", 372, "23:59:59");
    }

    @Override
    protected String getText(MinecraftClient client) {
        return LocalTime.now().format(FMT);
    }
}
