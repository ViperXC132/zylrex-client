package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;

public class CoordsPreciseHud extends TextHud {

    public CoordsPreciseHud() {
        super("coordsprecise", "Precise Coords", "Decimal XYZ position", 808, "0.00 0.00 0.00");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        return String.format("%.2f %.2f %.2f",
                client.player.getX(), client.player.getY(), client.player.getZ());
    }
}
