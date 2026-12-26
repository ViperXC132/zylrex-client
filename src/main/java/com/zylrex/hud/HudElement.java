package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement {

    private final String id;
    private final String name;
    private final String description;

    private boolean enabled;
    private float x = 4, y = 4;
    private float scale = 1f;

    private int textColor = 0xFFFFFFFF;
    private boolean chroma;
    private boolean background = true;
    private boolean border;
    private float padding = 4f;
    private boolean shadow = true;

    protected HudElement(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.enabled = false;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) { this.enabled = e; }

    public float getX() { return x; }
    public float getY() { return y; }
    public void setPosition(float x, float y) { this.x = x; this.y = y; }
    public float getScale() { return scale; }
    public void setScale(float s) { this.scale = Math.max(0.5f, Math.min(3f, s)); }

    public int getTextColor() { return textColor; }
    public void setTextColor(int c) { this.textColor = c; }
    public boolean isChroma() { return chroma; }
    public void setChroma(boolean c) { this.chroma = c; }
    public boolean hasBackground() { return background; }
    public void setBackground(boolean b) { this.background = b; }
    public boolean hasBorder() { return border; }
    public void setBorder(boolean b) { this.border = b; }
    public float getPadding() { return padding; }
    public void setPadding(float p) { this.padding = p; }
    public boolean hasShadow() { return shadow; }
    public void setShadow(boolean s) { this.shadow = s; }

    public boolean shouldRender(MinecraftClient client) {
        if (!enabled) return false;
        if (client == null) return false;
        if (client.options.hudHidden) return false;
        if (client.getDebugHud().shouldShowDebugHud()) return false;
        return true;
    }

    public abstract void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta);
    public abstract float getWidth(MinecraftClient client);
    public abstract float getHeight(MinecraftClient client);

    protected int resolveColor(DesignSystem ds) {
        if (!chroma) return textColor;
        float hue = (System.currentTimeMillis() % 3000) / 3000f;
        return hsbToRgb(hue, 0.7f, 1f) | 0xFF000000;
    }

    private static int hsbToRgb(float h, float s, float b) {
        float r = 0, g = 0, bl = 0;
        int i = (int) (h * 6);
        float f = h * 6 - i;
        float p = b * (1 - s);
        float q = b * (1 - f * s);
        float t = b * (1 - (1 - f) * s);
        switch (i % 6) {
            case 0 -> { r = b; g = t; bl = p; }
            case 1 -> { r = q; g = b; bl = p; }
            case 2 -> { r = p; g = b; bl = t; }
            case 3 -> { r = p; g = q; bl = b; }
            case 4 -> { r = t; g = p; bl = b; }
            case 5 -> { r = b; g = p; bl = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (bl * 255);
    }
}
