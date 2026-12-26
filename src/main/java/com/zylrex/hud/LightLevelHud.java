package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

public class LightLevelHud extends TextHud {

    public LightLevelHud() {
        super("light", "Light Level", "Block and sky light at feet", 420, "Light 15 / 15");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.player == null || client.world == null) return "";
        BlockPos pos = client.player.getBlockPos();
        int block = client.world.getLightLevel(LightType.BLOCK, pos);
        int sky = client.world.getLightLevel(LightType.SKY, pos);
        return "Light " + block + " / " + sky;
    }
}
