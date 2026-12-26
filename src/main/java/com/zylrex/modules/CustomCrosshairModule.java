package com.zylrex.modules;

import com.zylrex.core.Module;

public class CustomCrosshairModule extends Module {

    public enum Style { VANILLA, CROSS, CIRCLE, DOT, PLUS }

    private Style style = Style.CROSS;
    private int color = 0xFFFFFFFF;
    private int size = 6;
    private boolean outline = true;

    public CustomCrosshairModule() {
        super("crosshair", "Custom Crosshair", "Replace vanilla crosshair", Category.RENDER);
    }

    public Style getStyle() { return style; }
    public void setStyle(Style s) { this.style = s; }
    public int getColor() { return color; }
    public void setColor(int c) { this.color = c; }
    public int getSize() { return size; }
    public void setSize(int s) { this.size = Math.max(2, Math.min(20, s)); }
    public boolean hasOutline() { return outline; }
    public void setOutline(boolean o) { this.outline = o; }
}
