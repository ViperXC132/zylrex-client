package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;

public class CoordsHud extends HudElement {

    public CoordsHud() {
        super("coords", "Coordinates", "Player block position");
        setPosition(4, 20);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null) return;
        BlockPos p = client.player.getBlockPos();
        String text = String.format("%d %d %d", p.getX(), p.getY(), p.getZ());
        float px = getX(), py = getY(), pad = getPadding();
        float w = getWidth(client), h = getHeight(client);
        if (hasBackground()) Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        if (hasBorder()) Button.drawRoundBorder(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.border, 0.5f));
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("-99999 -99999 -99999") + getPadding() * 2;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 9 + getPadding() * 2;
    }
}
