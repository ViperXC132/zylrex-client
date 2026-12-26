package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class TargetHud extends HudElement {

    public TargetHud() {
        super("target", "Target", "Entity under crosshair");
        setPosition(4, 740);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof LivingEntity living)) return;

        String name = living.getName().getString();
        float hp = living.getHealth();
        float max = living.getMaxHealth();
        String line1 = name;
        String line2 = String.format("%.1f / %.1f", hp, max);

        float pad = getPadding();
        float px = getX(), py = getY();
        float w = Math.max(client.textRenderer.getWidth(line1), client.textRenderer.getWidth(line2)) + pad * 2;
        float h = 22 + pad * 2;

        if (hasBackground()) {
            Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.8f));
        }
        ctx.drawText(client.textRenderer, line1, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
        ctx.drawText(client.textRenderer, line2, (int) (px + pad), (int) (py + pad + 12), ds.textSecondary, hasShadow());

        float ratio = Math.max(0, Math.min(1, hp / Math.max(1, max)));
        int barY = (int) (py + h - 4);
        ctx.fill((int) px + 2, barY, (int) (px + w - 2), barY + 2, 0x44000000);
        ctx.fill((int) px + 2, barY, (int) (px + 2 + (w - 4) * ratio), barY + 2, ds.accent);
    }

    @Override
    public float getWidth(MinecraftClient client) { return 120; }

    @Override
    public float getHeight(MinecraftClient client) { return 30; }
}
