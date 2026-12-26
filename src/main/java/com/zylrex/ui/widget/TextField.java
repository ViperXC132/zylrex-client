package com.zylrex.ui.widget;

import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import org.lwjgl.glfw.GLFW;

public class TextField extends Widget {

    private String text = "";
    private String placeholder = "";
    private int cursor;
    private float cursorBlink;
    private int maxLength = 256;
    private java.util.function.Consumer<String> onChange;

    public TextField(DesignSystem ds) {
        super(ds);
        this.width = 180;
        this.height = 28;
    }

    public String getText() { return text; }

    public void setText(String t) {
        this.text = t == null ? "" : t;
        cursor = Math.min(cursor, text.length());
    }

    public void setPlaceholder(String p) { this.placeholder = p; }
    public void setMaxLength(int m) { this.maxLength = m; }
    public void setOnChange(java.util.function.Consumer<String> c) { this.onChange = c; }

    @Override
    public void tick(float delta) {
        super.tick(delta);
        if (focused) cursorBlink += delta;
        else cursorBlink = 0;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        tick(delta);

        int bg = enabled ? ds.panel : DesignSystem.withAlpha(ds.panel, 0.5f);
        int border = focused
                ? DesignSystem.withAlpha(ds.accent, 0.7f + 0.3f * focusAnim)
                : DesignSystem.withAlpha(ds.border, hovered ? 0.7f : 0.4f);

        Button.fillRound(ctx, x, y, width, height, ds.radiusSm, bg);
        Button.drawRoundBorder(ctx, x, y, width, height, ds.radiusSm, border);

        TextRenderer tr = client().textRenderer;
        float pad = 8;
        String display = text.isEmpty() && !focused ? placeholder : text;
        int col = text.isEmpty() && !focused ? ds.textDisabled : (enabled ? ds.textPrimary : ds.textDisabled);

        ctx.drawText(tr, trimToWidth(tr, display, (int) (width - pad * 2)), (int) (x + pad), (int) (y + (height - 8) / 2), col, false);

        if (focused && ((int) (cursorBlink * 2) % 2 == 0)) {
            String before = text.substring(0, Math.min(cursor, text.length()));
            int cx = (int) (x + pad + tr.getWidth(before));
            ctx.fill(cx, (int) (y + 6), cx + 1, (int) (y + height - 6), ds.textPrimary);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!visible || !enabled) return false;
        boolean inside = contains(mx, my);
        setFocused(inside);
        if (inside) {
            TextRenderer tr = client().textRenderer;
            float rel = (float) (mx - x - 8);
            int pos = 0;
            for (int i = 0; i < text.length(); i++) {
                if (tr.getWidth(text.substring(0, i + 1)) > rel) break;
                pos = i + 1;
            }
            cursor = pos;
            cursorBlink = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused || !enabled) return false;
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (cursor > 0 && !text.isEmpty()) {
                text = text.substring(0, cursor - 1) + text.substring(cursor);
                cursor--;
                notifyChange();
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DELETE) {
            if (cursor < text.length()) {
                text = text.substring(0, cursor) + text.substring(cursor + 1);
                notifyChange();
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT) { cursor = Math.max(0, cursor - 1); cursorBlink = 0; return true; }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) { cursor = Math.min(text.length(), cursor + 1); cursorBlink = 0; return true; }
        if (keyCode == GLFW.GLFW_KEY_HOME) { cursor = 0; return true; }
        if (keyCode == GLFW.GLFW_KEY_END) { cursor = text.length(); return true; }
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!focused || !enabled) return false;
        if (chr < 32 || chr == 127) return false;
        if (text.length() >= maxLength) return true;
        text = text.substring(0, cursor) + chr + text.substring(cursor);
        cursor++;
        notifyChange();
        return true;
    }

    private void notifyChange() {
        if (onChange != null) onChange.accept(text);
    }

    private static String trimToWidth(TextRenderer tr, String s, int maxW) {
        if (tr.getWidth(s) <= maxW) return s;
        while (s.length() > 0 && tr.getWidth(s + "...") > maxW) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "...";
    }
}
