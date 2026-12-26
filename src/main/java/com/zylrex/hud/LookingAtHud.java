package com.zylrex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class LookingAtHud extends TextHud {

    public LookingAtHud() {
        super("lookingat", "Looking At", "Block under crosshair", 436, "Stone [0 0 0]");
    }

    @Override
    protected String getText(MinecraftClient client) {
        if (client.world == null || client.crosshairTarget == null) return "";
        if (client.crosshairTarget.getType() != HitResult.Type.BLOCK) return "";
        BlockHitResult hit = (BlockHitResult) client.crosshairTarget;
        BlockPos p = hit.getBlockPos();
        String id = client.world.getBlockState(p).getBlock().getName().getString();
        return id + " [" + p.getX() + " " + p.getY() + " " + p.getZ() + "]";
    }
}
