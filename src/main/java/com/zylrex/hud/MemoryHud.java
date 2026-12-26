package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class MemoryHud extends HudElement {

    public MemoryHud() {
        super("memory", "Memory", "JVM used / max MB");
        setPosition(4, 324);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client)) return;
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long max = rt.maxMemory() / (1024 * 1024);
        String text = used + " / " + max + " MB";
        float px = getX(), py = getY(), pad = getPadding();
        float w = getWidth(client), h = getHeight(client);
        if (hasBackground()) Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient c) { return c.textRenderer.getWidth("9999 / 9999 MB") + getPadding() * 2; }
    @Override
    public float getHeight(MinecraftClient c) { return 9 + getPadding() * 2; }
}
