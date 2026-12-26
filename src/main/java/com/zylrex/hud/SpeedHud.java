package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

public class SpeedHud extends HudElement {

    public SpeedHud() {
        super("speed", "Speed", "Horizontal speed m/s");
        setPosition(4, 292);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null) return;
        Vec3d v = client.player.getVelocity();
        double speed = Math.sqrt(v.x * v.x + v.z * v.z) * 20;
        String text = String.format("%.2f m/s", speed);
        float px = getX(), py = getY(), pad = getPadding();
        float w = getWidth(client), h = getHeight(client);
        if (hasBackground()) Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient c) { return c.textRenderer.getWidth("99.99 m/s") + getPadding() * 2; }
    @Override
    public float getHeight(MinecraftClient c) { return 9 + getPadding() * 2; }
}
