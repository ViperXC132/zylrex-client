package com.zylrex.ui.widget;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.gui.DrawContext;

public class Toggle extends Widget {

    private boolean value;
    private float knobAnim;
    private Runnable onChange;

    public Toggle(DesignSystem ds, boolean initial) {
        super(ds);
        this.value = initial;
        this.knobAnim = initial ? 1f : 0f;
        this.width = 36;
        this.height = 20;
    }

    public boolean getValue() { return value; }

    public void setValue(boolean v, boolean notify) {
        if (this.value == v) return;
        this.value = v;
        if (notify && onChange != null) onChange.run();
    }

    public void setOnChange(Runnable r) { this.onChange = r; }

    @Override
    public void tick(float delta) {
        super.tick(delta);
        float speed = 1f / Math.max(0.001f, ds.anim(ds.animFast));
        knobAnim = approach(knobAnim, value ? 1f : 0f, delta * speed);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        tick(delta);

        int trackOff = DesignSystem.withAlpha(ds.panelHover, enabled ? 1f : 0.5f);
        int trackOn = DesignSystem.withAlpha(ds.accent, enabled ? 1f : 0.5f);
        int track = lerpColor(trackOff, trackOn, knobAnim);

        Button.fillRound(ctx, x, y, width, height, height / 2f, track);
        if (focused) {
            Button.drawRoundBorder(ctx, x, y, width, height, height / 2f,
                    DesignSystem.withAlpha(ds.accent, 0.7f));
        }

        float knobSize = height - 4;
        float knobX = x + 2 + (width - knobSize - 4) * knobAnim;
        float knobY = y + 2;
        int knobCol = enabled ? 0xFFFFFFFF : 0xFFAAAAAA;
        Button.fillRound(ctx, knobX, knobY, knobSize, knobSize, knobSize / 2f, knobCol);

        if (enabled) {
            Button.fillRound(ctx, knobX + 0.5f, knobY + 1, knobSize, knobSize, knobSize / 2f,
                    DesignSystem.withAlpha(ds.shadow, 0.3f));
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!visible || !enabled || !contains(mx, my) || button != 0) return false;
        setValue(!value, true);
        return true;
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
