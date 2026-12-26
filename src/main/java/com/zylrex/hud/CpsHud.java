package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsHud extends HudElement {

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();

    public CpsHud() {
        super("cps", "CPS", "Clicks per second (LMB / RMB)");
        setPosition(4, 120);
    }

    public void onClick(boolean left) {
        long now = System.currentTimeMillis();
        (left ? leftClicks : rightClicks).addLast(now);
        prune(left ? leftClicks : rightClicks, now);
    }

    private void prune(Deque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.removeFirst();
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client)) return;
        long now = System.currentTimeMillis();
        prune(leftClicks, now);
        prune(rightClicks, now);
        String text = leftClicks.size() + " | " + rightClicks.size() + " CPS";
        float w = getWidth(client), h = getHeight(client), px = getX(), py = getY(), pad = getPadding();
        if (hasBackground()) {
            Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        }
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("99 | 99 CPS") + getPadding() * 2;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 9 + getPadding() * 2;
    }
}
