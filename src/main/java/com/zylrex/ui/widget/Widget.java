package com.zylrex.ui.widget;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.MinecraftClient;

public abstract class Widget {
    protected float x, y, width, height;
    protected boolean visible = true;
    protected boolean enabled = true;
    protected boolean hovered, pressed, focused, selected;
    protected float hoverAnim, pressAnim, focusAnim;
    protected Runnable onClick;
    protected String tooltip;
    protected final DesignSystem ds;

    public Widget(DesignSystem ds) { this.ds = ds; }

    public void setBounds(float x, float y, float w, float h) { this.x = x; this.y = y; this.width = w; this.height = h; }
    public boolean contains(double mx, double my) { return mx >= x && mx < x + width && my >= y && my < y + height; }

    public void tick(float delta) {
        float speed = 1f / Math.max(0.001f, ds.anim(ds.animHover));
        hoverAnim = approach(hoverAnim, hovered && enabled ? 1f : 0f, delta * speed);
        pressAnim = approach(pressAnim, pressed && enabled ? 1f : 0f, delta * speed * 1.5f);
        focusAnim = approach(focusAnim, focused && enabled ? 1f : 0f, delta * speed);
    }

    protected static float approach(float c, float t, float d) {
        if (c < t) return Math.min(c + d, t);
        if (c > t) return Math.max(c - d, t);
        return t;
    }

    public abstract void render(DrawContext ctx, int mouseX, int mouseY, float delta);

    public boolean mouseClicked(double mx, double my, int button) {
        if (!visible || !enabled || !contains(mx, my)) return false;
        if (button == 0) { pressed = true; return true; }
        return false;
    }

    public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && pressed) {
            pressed = false;
            if (enabled && contains(mx, my) && onClick != null) onClick.run();
            return true;
        }
        return false;
    }

    public void mouseMoved(double mx, double my) { hovered = visible && enabled && contains(mx, my); }
    public boolean keyPressed(int k, int s, int m) { return false; }
    public boolean charTyped(char c, int m) { return false; }

    public void setOnClick(Runnable r) { onClick = r; }
    public void setTooltip(String t) { tooltip = t; }
    public void setEnabled(boolean e) { enabled = e; if (!e) hovered = pressed = false; }
    public void setVisible(boolean v) { visible = v; }
    public void setFocused(boolean f) { focused = f; }
    public void setSelected(boolean s) { selected = s; }

    public boolean isVisible() { return visible; }
    public boolean isEnabled() { return enabled; }
    public boolean isHovered() { return hovered; }
    public boolean isFocused() { return focused; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public String getTooltip() { return tooltip; }
    protected MinecraftClient client() { return MinecraftClient.getInstance(); }
}
