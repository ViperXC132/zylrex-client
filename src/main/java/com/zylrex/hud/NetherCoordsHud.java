package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class NetherCoordsHud extends TextHud {

    public NetherCoordsHud() {
        super("nethercoords", "Nether Coords", "Overworld <-> Nether conversion", 564, "OW 0 0  ·  N 0 0");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null || client.world == null) return "";
        BlockPos p = client.player.getBlockPos();
        String dim = client.world.getRegistryKey().getValue().getPath();
        if (dim.contains("nether")) {
            return String.format("OW %d %d  ·  N %d %d", p.getX() * 8, p.getZ() * 8, p.getX(), p.getZ());
        }
        return String.format("OW %d %d  ·  N %d %d", p.getX(), p.getZ(), p.getX() / 8, p.getZ() / 8);
    }
}
