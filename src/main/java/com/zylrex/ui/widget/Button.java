package com.zylrex.ui.widget;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

public class Button extends Widget {

    private String label;
    private boolean primary;
    private boolean compact;

    public Button(DesignSystem ds, String label) {
        super(ds);
        this.label = label;
        this.width = 120;
        this.height = 28;
    }

    public Button primary() {
        this.primary = true;
        return this;
    }

    public Button compact() {
        this.compact = true;
        this.height = 22;
        return this;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        tick(delta);

        int bg;
        int borderCol;
        int textCol;

        if (!enabled) {
            bg = DesignSystem.withAlpha(ds.panel, 0.5f);
            borderCol = DesignSystem.withAlpha(ds.border, 0.3f);
            textCol = ds.textDisabled;
        } else if (primary) {
            int base = ds.accent;
            if (pressAnim > 0.01f) base = DesignSystem.lighten(ds.accentPressed, 0);
            else if (hoverAnim > 0.01f) base = lerpColor(ds.accent, ds.accentHover, hoverAnim);
            bg = base;
            borderCol = DesignSystem.withAlpha(0xFFFFFFFF, 0.15f + 0.2f * focusAnim);
            textCol = 0xFFFFFFFF;
        } else {
            int base = ds.panel;
            if (pressAnim > 0.01f) base = ds.panelPressed;
            else if (hoverAnim > 0.01f) base = lerpColor(ds.panel, ds.panelHover, hoverAnim);
            bg = base;
            borderCol = focused
                    ? DesignSystem.withAlpha(ds.accent, 0.6f + 0.4f * focusAnim)
                    : DesignSystem.withAlpha(ds.border, 0.5f + 0.3f * hoverAnim);
            textCol = ds.textPrimary;
        }

        if (enabled && hoverAnim > 0.05f) {
            fillRound(ctx, x + 1, y + 2, width, height, ds.radiusMd, DesignSystem.withAlpha(ds.shadow, 0.25f * hoverAnim));
        }

        fillRound(ctx, x, y, width, height, ds.radiusMd, bg);
        drawRoundBorder(ctx, x, y, width, height, ds.radiusMd, borderCol);

        TextRenderer tr = client().textRenderer;
        float scale = compact ? 0.9f : 1f;
        int textW = tr.getWidth(label);
        float tx = x + (width - textW * scale) / 2f;
        float ty = y + (height - 8 * scale) / 2f;
        ctx.drawText(tr, label, (int) tx, (int) ty, textCol, false);
    }

    private static int lerpColor(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (a >> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int ra = (int) (aa + (ba - aa) * t);
        int rr = (int) (ar + (br - ar) * t);
        int rg = (int) (ag + (bg - ag) * t);
        int rb = (int) (ab + (bb - ab) * t);
        return (ra << 24) | (rr << 16) | (rg << 8) | rb;
    }

    public static void fillRound(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        int ix = (int) x, iy = (int) y, iw = (int) w, ih = (int) h, ir = (int) Math.min(r, Math.min(w, h) / 2);
        ctx.fill(ix + ir, iy, ix + iw - ir, iy + ih, color);
        ctx.fill(ix, iy + ir, ix + iw, iy + ih - ir, color);
        ctx.fill(ix, iy, ix + ir, iy + ir, color);
        ctx.fill(ix + iw - ir, iy, ix + iw, iy + ir, color);
        ctx.fill(ix, iy + ih - ir, ix + ir, iy + ih, color);
        ctx.fill(ix + iw - ir, iy + ih - ir, ix + iw, iy + ih, color);
    }

    public static void drawRoundBorder(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        int ix = (int) x, iy = (int) y, iw = (int) w, ih = (int) h;
        ctx.fill(ix + 1, iy, ix + iw - 1, iy + 1, color);
        ctx.fill(ix + 1, iy + ih - 1, ix + iw - 1, iy + ih, color);
        ctx.fill(ix, iy + 1, ix + 1, iy + ih - 1, color);
        ctx.fill(ix + iw - 1, iy + 1, ix + iw, iy + ih - 1, color);
    }
}
