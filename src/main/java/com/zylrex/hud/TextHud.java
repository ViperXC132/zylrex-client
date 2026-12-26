package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class TextHud extends HudElement {

    private final String widthSample;

    protected TextHud(String id, String name, String description, float defaultY, String widthSample) {
        super(id, name, description);
        setPosition(4, defaultY);
        this.widthSample = widthSample;
    }

    protected abstract String getText(MinecraftClient client);

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client)) return;
        String text = getText(client);
        if (text == null || text.isEmpty()) return;
        float px = getX(), py = getY(), pad = getPadding();
        float w = Math.max(getWidth(client), client.textRenderer.getWidth(text) + pad * 2);
        float h = getHeight(client);
        if (hasBackground()) {
            Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        }
        if (hasBorder()) {
            Button.drawRoundBorder(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.border, 0.5f));
        }
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth(widthSample) + getPadding() * 2;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 9 + getPadding() * 2;
    }
}
