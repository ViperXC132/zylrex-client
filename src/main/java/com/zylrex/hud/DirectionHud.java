package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class DirectionHud extends HudElement {

    private static final String[] DIRS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public DirectionHud() {
        super("direction", "Direction", "Facing compass");
        setPosition(4, 276);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null) return;
        float yaw = client.player.getYaw() % 360;
        if (yaw < 0) yaw += 360;
        int idx = (int) Math.floor((yaw + 22.5f) / 45f) % 8;
        String text = DIRS[idx] + " " + String.format("%.0f", yaw);
        float px = getX(), py = getY(), pad = getPadding();
        float w = getWidth(client), h = getHeight(client);
        if (hasBackground()) {
            Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        }
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("NW 360") + getPadding() * 2;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 9 + getPadding() * 2;
    }
}
