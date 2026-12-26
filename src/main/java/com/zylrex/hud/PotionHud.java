package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.Collection;

public class PotionHud extends HudElement {

    public PotionHud() {
        super("potions", "Potion Timers", "Active effects with remaining time");
        setPosition(4, 220);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null) return;
        Collection<StatusEffectInstance> effects = client.player.getStatusEffects();
        if (effects.isEmpty()) return;

        float px = getX(), py = getY();
        int row = 0;
        for (StatusEffectInstance e : effects) {
            int duration = e.getDuration();
            String name = e.getEffectType().value().getName().getString();
            String time = formatTicks(duration);
            boolean flash = duration < 100 && (System.currentTimeMillis() / 200) % 2 == 0;
            int col = flash ? ds.warning : resolveColor(ds);

            float iy = py + row * 12;
            if (hasBackground()) {
                Button.fillRound(ctx, px, iy, getWidth(client), 11, 2, DesignSystem.withAlpha(ds.panel, 0.7f));
            }
            ctx.drawText(client.textRenderer, name + " " + time, (int) (px + 2), (int) (iy + 2), col, hasShadow());
            row++;
        }
    }

    private static String formatTicks(int ticks) {
        int sec = ticks / 20;
        int m = sec / 60;
        int s = sec % 60;
        return String.format("%d:%02d", m, s);
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return 100;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        int n = client.player != null ? client.player.getStatusEffects().size() : 1;
        return Math.max(12, n * 12);
    }
}
