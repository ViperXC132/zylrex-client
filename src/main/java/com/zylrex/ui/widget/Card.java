package com.zylrex.ui.widget;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

public class Card extends Widget {

    private String title = "";
    private String subtitle = "";
    private boolean accentBar;

    public Card(DesignSystem ds) {
        super(ds);
        this.width = 200;
        this.height = 72;
    }

    public Card title(String t) { this.title = t; return this; }
    public Card subtitle(String s) { this.subtitle = s; return this; }
    public Card withAccentBar() { this.accentBar = true; return this; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        tick(delta);

        int bg = hovered && enabled
                ? lerpColor(ds.panel, ds.panelHover, hoverAnim)
                : ds.panel;
        int border = focused
                ? DesignSystem.withAlpha(ds.accent, 0.6f)
                : DesignSystem.withAlpha(ds.border, 0.35f + 0.25f * hoverAnim);

        if (enabled && hoverAnim > 0.05f) {
            Button.fillRound(ctx, x + 1, y + 2, width, height, ds.radiusMd,
                    DesignSystem.withAlpha(ds.shadow, 0.2f * hoverAnim));
        }

        Button.fillRound(ctx, x, y, width, height, ds.radiusMd, bg);
        Button.drawRoundBorder(ctx, x, y, width, height, ds.radiusMd, border);

        if (accentBar) {
            ctx.fill((int) x, (int) (y + 4), (int) (x + 3), (int) (y + height - 4), ds.accent);
        }

        TextRenderer tr = client().textRenderer;
        float tx = x + (accentBar ? 12 : 10);
        ctx.drawText(tr, title, (int) tx, (int) (y + 12), ds.textPrimary, false);
        if (subtitle != null && !subtitle.isEmpty()) {
            ctx.drawText(tr, subtitle, (int) tx, (int) (y + 28), ds.textSecondary, false);
        }
    }

    private static int lerpColor(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (a >> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (aa + (ba - aa) * t) << 24)
                | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8)
                | (int) (ab + (bb - ab) * t);
    }
}
