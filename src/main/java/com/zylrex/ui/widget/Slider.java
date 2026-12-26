package com.zylrex.ui.widget;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

public class Slider extends Widget {

    private final String label;
    private double min, max, value;
    private boolean dragging;
    private java.util.function.DoubleConsumer onChange;

    public Slider(DesignSystem ds, String label, double min, double max, double initial) {
        super(ds);
        this.label = label;
        this.min = min;
        this.max = max;
        this.value = clamp(initial, min, max);
        this.width = 160;
        this.height = 36;
    }

    public double getValue() { return value; }

    public void setValue(double v, boolean notify) {
        double nv = clamp(v, min, max);
        if (Math.abs(nv - value) < 1e-9) return;
        value = nv;
        if (notify && onChange != null) onChange.accept(value);
    }

    public void setOnChange(java.util.function.DoubleConsumer c) { this.onChange = c; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        tick(delta);

        TextRenderer tr = client().textRenderer;
        ctx.drawText(tr, label, (int) x, (int) y, enabled ? ds.textSecondary : ds.textDisabled, false);

        String valStr = format(value);
        int vw = tr.getWidth(valStr);
        ctx.drawText(tr, valStr, (int) (x + width - vw), (int) y, enabled ? ds.textPrimary : ds.textDisabled, false);

        float trackY = y + 18;
        float trackH = 4;
        float trackX = x;
        float trackW = width;

        Button.fillRound(ctx, trackX, trackY, trackW, trackH, 2, DesignSystem.withAlpha(ds.panelHover, enabled ? 1f : 0.4f));

        float t = (float) ((value - min) / (max - min));
        float fillW = trackW * t;
        if (fillW > 0) {
            Button.fillRound(ctx, trackX, trackY, fillW, trackH, 2,
                    DesignSystem.withAlpha(ds.accent, enabled ? 1f : 0.4f));
        }

        float knobR = 7;
        float knobX = trackX + fillW - knobR;
        float knobY = trackY + trackH / 2f - knobR;
        int knobCol = enabled ? (hovered || dragging ? ds.accentHover : 0xFFFFFFFF) : 0xFF888888;
        Button.fillRound(ctx, knobX, knobY, knobR * 2, knobR * 2, knobR, knobCol);
        if (focused || dragging) {
            Button.drawRoundBorder(ctx, knobX - 1, knobY - 1, knobR * 2 + 2, knobR * 2 + 2, knobR + 1,
                    DesignSystem.withAlpha(ds.accent, 0.8f));
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!visible || !enabled || button != 0) return false;
        if (contains(mx, my)) {
            dragging = true;
            updateFromMouse(mx);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            return true;
        }
        return false;
    }

    public void mouseDragged(double mx, double my) {
        if (dragging) updateFromMouse(mx);
    }

    private void updateFromMouse(double mx) {
        float t = (float) ((mx - x) / width);
        t = Math.max(0, Math.min(1, t));
        setValue(min + t * (max - min), true);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static String format(double v) {
        if (Math.abs(v - Math.round(v)) < 1e-6) return String.valueOf((long) Math.round(v));
        return String.format("%.2f", v);
    }
}
