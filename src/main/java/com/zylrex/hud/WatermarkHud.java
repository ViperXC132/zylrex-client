package com.zylrex.hud;

import com.zylrex.ZylrexClient;
import net.minecraft.client.MinecraftClient;

public class WatermarkHud extends TextHud {

    public WatermarkHud() {
        super("watermark", "Watermark", "Zylrex brand mark", 612, "Zylrex 1.0.0");
    }

    @Override
    protected String getText(MinecraftClient client) {
        return "Zylrex " + ZylrexClient.VERSION;
    }
}
