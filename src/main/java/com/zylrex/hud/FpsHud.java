package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsHud extends HudElement {

    public FpsHud() {
        super("fps", "FPS", "Current frames per second");
        setPosition(4, 4);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client)) return;
        String text = client.getCurrentFps() + " FPS";
        float px = getX(), py = getY(), pad = getPadding();
        float w = getWidth(client), h = getHeight(client);
        if (hasBackground()) Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        if (hasBorder()) Button.drawRoundBorder(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.border, 0.5f));
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("999 FPS") + getPadding() * 2;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 9 + getPadding() * 2;
    }
}
