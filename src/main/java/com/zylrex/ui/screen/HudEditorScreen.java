package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.hud.HudElement;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends ZylrexScreen {

    private HudElement dragging;
    private HudElement selected;
    private double dragOffX, dragOffY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"), parent);
    }

    @Override
    protected void build() {
        Button done = new Button(ds, "Done").primary();
        done.setBounds(width - 100, 8, 80, 24);
        done.setOnClick(this::close);
        add(done);

        Button reset = new Button(ds, "Reset layout").compact();
        reset.setBounds(width - 200, 8, 90, 24);
        reset.setOnClick(() -> {
            var hud = ZylrexClient.getInstance().getHudManager();
            if (hud == null) return;
            float y = 4;
            for (HudElement e : hud.getAll()) {
                e.setPosition(4, y);
                y += 16;
            }
        });
        add(reset);

        Button enableAll = new Button(ds, "Enable all").compact();
        enableAll.setBounds(16, 8, 80, 24);
        enableAll.setOnClick(() -> {
            var hud = ZylrexClient.getInstance().getHudManager();
            if (hud != null) hud.getAll().forEach(h -> h.setEnabled(true));
        });
        add(enableAll);

        Button disableAll = new Button(ds, "Disable all").compact();
        disableAll.setBounds(100, 8, 80, 24);
        disableAll.setOnClick(() -> {
            var hud = ZylrexClient.getInstance().getHudManager();
            if (hud != null) hud.getAll().forEach(h -> h.setEnabled(false));
        });
        add(disableAll);
    }

    @Override
    protected void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
        for (int x = 0; x < width; x += 20) ctx.fill(x, 0, x + 1, height, 0x22FFFFFF);
        for (int y = 0; y < height; y += 20) ctx.fill(0, y, width, y + 1, 0x22FFFFFF);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        var z = ZylrexClient.getInstance();
        if (z == null || z.getHudManager() == null) return;
        var client = this.client;
        for (HudElement e : z.getHudManager().getAll()) {
            float px = e.getX(), py = e.getY();
            float w = e.getWidth(client), h = e.getHeight(client);
            boolean sel = e == selected;
            int border = sel ? ds.accent : (e.isEnabled() ? 0x88FFFFFF : 0x44FF6666);
            Button.drawRoundBorder(ctx, px - 1, py - 1, w + 2, h + 2, 2, border);
            try {
                boolean was = e.isEnabled();
                e.setEnabled(true);
                e.render(ctx, client, ds, delta);
                e.setEnabled(was);
            } catch (Throwable ignored) {}
            ctx.drawText(client.textRenderer, e.getName(), (int) px, (int) (py - 10),
                    e.isEnabled() ? ds.textPrimary : ds.textDisabled, false);
        }
        ctx.drawText(client.textRenderer, "Drag HUDs · Arrows nudge · Del toggles · Esc done", 16, height - 16, ds.textSecondary, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        var hud = ZylrexClient.getInstance().getHudManager();
        if (hud == null || button != 0) return false;
        for (int i = hud.getAll().size() - 1; i >= 0; i--) {
            HudElement e = hud.getAll().get(i);
            float w = e.getWidth(client), h = e.getHeight(client);
            if (mx >= e.getX() && mx < e.getX() + w && my >= e.getY() && my < e.getY() + h) {
                selected = e;
                dragging = e;
                dragOffX = mx - e.getX();
                dragOffY = my - e.getY();
                return true;
            }
        }
        selected = null;
        return false;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            float nx = (float) (mx - dragOffX);
            float ny = (float) (my - dragOffY);
            nx = Math.round(nx / 5f) * 5f;
            ny = Math.round(ny / 5f) * 5f;
            nx = Math.max(0, Math.min(width - 10, nx));
            ny = Math.max(24, Math.min(height - 10, ny));
            dragging.setPosition(nx, ny);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (selected != null) {
            float step = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1;
            if (keyCode == GLFW.GLFW_KEY_LEFT) { selected.setPosition(selected.getX() - step, selected.getY()); return true; }
            if (keyCode == GLFW.GLFW_KEY_RIGHT) { selected.setPosition(selected.getX() + step, selected.getY()); return true; }
            if (keyCode == GLFW.GLFW_KEY_UP) { selected.setPosition(selected.getX(), selected.getY() - step); return true; }
            if (keyCode == GLFW.GLFW_KEY_DOWN) { selected.setPosition(selected.getX(), selected.getY() + step); return true; }
            if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                selected.setEnabled(!selected.isEnabled());
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
