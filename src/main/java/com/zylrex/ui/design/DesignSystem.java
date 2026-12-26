package com.zylrex.ui.design;

import com.zylrex.config.ConfigManager;

/**
 * Single source of truth for every visual constant.
 * Change a value here and the whole client updates.
 */
public final class DesignSystem {

    // Colors (ARGB)
    public int background = 0xE0101018;
    public int panel = 0xF0181824;
    public int panelHover = 0xF0222230;
    public int panelPressed = 0xF00E0E16;
    public int border = 0x40FFFFFF;
    public int borderFocused = 0xA0FFFFFF;
    public int textPrimary = 0xFFF0F0F5;
    public int textSecondary = 0xFFA0A0B0;
    public int textDisabled = 0xFF606070;
    public int accent = 0xFF6C5CE7;
    public int accentHover = 0xFF7D6FF0;
    public int accentPressed = 0xFF5A4BD6;
    public int success = 0xFF2ECC71;
    public int warning = 0xFFF1C40F;
    public int error = 0xFFE74C3C;
    public int shadow = 0x60000000;

    public int statusOk = 0xFF2ECC71;
    public int statusWarn = 0xFFF39C12;
    public int statusError = 0xFFE74C3C;
    public int statusInfo = 0xFF3498DB;

    // Spacing
    public float spaceXs = 4f;
    public float spaceSm = 8f;
    public float spaceMd = 12f;
    public float spaceLg = 16f;
    public float spaceXl = 24f;
    public float space2xl = 32f;

    // Corners
    public float radiusSm = 4f;
    public float radiusMd = 8f;
    public float radiusLg = 12f;
    public float radiusXl = 16f;
    public float radiusPill = 999f;

    // Type scale
    public float textXs = 9f;
    public float textSm = 11f;
    public float textMd = 13f;
    public float textLg = 15f;
    public float textXl = 18f;
    public float text2xl = 22f;
    public float text3xl = 28f;

    // Animation timings (seconds)
    public float animFast = 0.12f;
    public float animNormal = 0.20f;
    public float animSlow = 0.35f;
    public float animHover = 0.15f;

    // Accessibility
    public float textScale = 1.0f;
    public boolean highContrast = false;
    public boolean reducedMotion = false;
    public boolean colorblindMode = false;

    public DesignSystem() {
    }

    public void applyFromConfig(ConfigManager config) {
        if (config == null) return;

        Integer storedAccent = config.getInt("ui.accent");
        if (storedAccent != null) {
            this.accent = storedAccent;
            this.accentHover = lighten(storedAccent, 0.12f);
            this.accentPressed = darken(storedAccent, 0.12f);
        }

        Float scale = config.getFloat("ui.textScale");
        if (scale != null) {
            this.textScale = Math.max(0.75f, Math.min(1.5f, scale));
        }

        Boolean hc = config.getBoolean("ui.highContrast");
        if (hc != null) this.highContrast = hc;

        Boolean rm = config.getBoolean("ui.reducedMotion");
        if (rm != null) this.reducedMotion = rm;

        Boolean cb = config.getBoolean("ui.colorblind");
        if (cb != null) {
            this.colorblindMode = cb;
            if (cb) {
                this.statusOk = 0xFF0072B2;
                this.statusWarn = 0xFFE69F00;
                this.statusError = 0xFFD55E00;
                this.statusInfo = 0xFF56B4E9;
            }
        }

        if (highContrast) {
            this.panel = 0xFF0A0A10;
            this.textPrimary = 0xFFFFFFFF;
            this.border = 0x80FFFFFF;
        }
    }

    public float scaled(float value) {
        return value * textScale;
    }

    public static int withAlpha(int argb, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int lighten(int argb, float amount) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        r = Math.min(255, r + Math.round((255 - r) * amount));
        g = Math.min(255, g + Math.round((255 - g) * amount));
        b = Math.min(255, b + Math.round((255 - b) * amount));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int darken(int argb, float amount) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        r = Math.max(0, r - Math.round(r * amount));
        g = Math.max(0, g - Math.round(g * amount));
        b = Math.max(0, b - Math.round(b * amount));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public float anim(float base) {
        return reducedMotion ? 0.01f : base;
    }
}
