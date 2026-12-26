package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Widget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public abstract class ZylrexScreen extends Screen {

    protected final DesignSystem ds;
    protected final List<Widget> widgets = new ArrayList<>();
    protected final Screen parent;
    protected int focusedIndex = -1;
    protected float openAnim;

    protected ZylrexScreen(Text title, Screen parent) {
        super(title);
        this.parent = parent;
        ZylrexClient client = ZylrexClient.getInstance();
        this.ds = client != null && client.getDesignSystem() != null
                ? client.getDesignSystem()
                : new DesignSystem();
    }

    protected void add(Widget w) {
        widgets.add(w);
    }

    @Override
    protected void init() {
        widgets.clear();
        focusedIndex = -1;
        openAnim = 0;
        build();
    }

    protected abstract void build();

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        openAnim = Math.min(1f, openAnim + delta / ds.anim(ds.animNormal));

        renderBackground(ctx, mouseX, mouseY, delta);
        renderContent(ctx, mouseX, mouseY, delta);

        String tip = null;
        for (Widget w : widgets) {
            if (!w.isVisible()) continue;
            w.mouseMoved(mouseX, mouseY);
            w.render(ctx, mouseX, mouseY, delta);
            if (w.isHovered() && w.getTooltip() != null) tip = w.getTooltip();
        }

        if (tip != null) {
            renderTooltip(ctx, tip, mouseX, mouseY);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    protected void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, DesignSystem.withAlpha(0xFF000000, 0.55f * openAnim));
    }

    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    protected void renderTooltip(DrawContext ctx, String text, int mx, int my) {
        var tr = client.textRenderer;
        int tw = tr.getWidth(text) + 10;
        int th = 16;
        int tx = Math.min(mx + 12, width - tw - 4);
        int ty = Math.min(my + 12, height - th - 4);
        ctx.fill(tx, ty, tx + tw, ty + th, 0xF0101018);
        ctx.fill(tx, ty, tx + tw, ty + 1, ds.accent);
        ctx.drawText(tr, text, tx + 5, ty + 4, ds.textPrimary, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget w = widgets.get(i);
            if (w.mouseClicked(mx, my, button)) {
                setFocus(i);
                return true;
            }
        }
        setFocus(-1);
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        for (Widget w : widgets) {
            if (w.mouseReleased(mx, my, button)) return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            cycleFocus((modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1);
            return true;
        }
        if (focusedIndex >= 0 && focusedIndex < widgets.size()) {
            if (widgets.get(focusedIndex).keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (focusedIndex >= 0 && focusedIndex < widgets.size()) {
            if (widgets.get(focusedIndex).charTyped(chr, modifiers)) return true;
        }
        return super.charTyped(chr, modifiers);
    }

    protected void setFocus(int index) {
        if (focusedIndex >= 0 && focusedIndex < widgets.size()) {
            widgets.get(focusedIndex).setFocused(false);
        }
        focusedIndex = index;
        if (focusedIndex >= 0 && focusedIndex < widgets.size()) {
            widgets.get(focusedIndex).setFocused(true);
        }
    }

    protected void cycleFocus(int dir) {
        if (widgets.isEmpty()) return;
        int start = focusedIndex;
        int n = widgets.size();
        for (int i = 0; i < n; i++) {
            int idx = Math.floorMod(start + dir * (i + 1), n);
            Widget w = widgets.get(idx);
            if (w.isVisible() && w.isEnabled()) {
                setFocus(idx);
                return;
            }
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
