package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public class ChunkCoordsHud extends TextHud {

    public ChunkCoordsHud() {
        super("chunk", "Chunk", "Chunk X / Z and local", 580, "Chunk 12 34 (5 7)");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null) return "";
        BlockPos p = client.player.getBlockPos();
        ChunkPos c = new ChunkPos(p);
        int lx = p.getX() & 15;
        int lz = p.getZ() & 15;
        return String.format("Chunk %d %d (%d %d)", c.x, c.z, lx, lz);
    }
}
