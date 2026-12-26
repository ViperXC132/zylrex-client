package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.hud.HudElement;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends ZylrexScreen {
    private HudElement dragging;
    private HudElement selected;
    private double dragOffX, dragOffY;

    public HudEditorScreen(Screen parent) { super(Text.literal("HUD Editor"), parent); }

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
            for (HudElement element : hud.getAll()) {
                element.setPosition(4, y);
                y += 16;
            }
        });
        add(reset);

        Button enableAll = new Button(ds, "Enable all").compact();
        enableAll.setBounds(16, 8, 80, 24);
        enableAll.setOnClick(() -> {
            var hud = ZylrexClient.getInstance().getHudManager();
            if (hud != null) hud.getAll().forEach(element -> element.setEnabled(true));
        });
        add(enableAll);

        Button disableAll = new Button(ds, "Disable all").compact();
        disableAll.setBounds(100, 8, 80, 24);
        disableAll.setOnClick(() -> {
            var hud = ZylrexClient.getInstance().getHudManager();
            if (hud != null) hud.getAll().forEach(element -> element.setEnabled(false));
        });
        add(disableAll);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
        for (int x = 0; x < width; x += 20) ctx.fill(x, 0, x + 1, height, 0x22FFFFFF);
        for (int y = 0; y < height; y += 20) ctx.fill(0, y, width, y + 1, 0x22FFFFFF);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        var z = ZylrexClient.getInstance();
        if (z == null || z.getHudManager() == null || client == null) return;
        for (HudElement element : z.getHudManager().getAll()) {
            float px = element.getX(), py = element.getY();
            float w = element.getWidth(client), h = element.getHeight(client);
            boolean isSelected = element == selected;
            int border = isSelected ? ds.accent : (element.isEnabled() ? 0x88FFFFFF : 0x44FF6666);
            Button.drawRoundBorder(ctx, px - 1, py - 1, w + 2, h + 2, 2, border);
            boolean wasEnabled = element.isEnabled();
            try {
                element.setEnabled(true);
                element.render(ctx, client, ds, delta);
            } catch (Throwable ignored) {
            } finally {
                element.setEnabled(wasEnabled);
            }
            ctx.drawText(client.textRenderer, element.getName(), (int) px, (int) (py - 10),
                    element.isEnabled() ? ds.textPrimary : ds.textDisabled, false);
        }
        ctx.drawText(client.textRenderer, "Drag HUDs · Arrows nudge · Del toggles · Esc done",
                16, height - 16, ds.textSecondary, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        var hud = ZylrexClient.getInstance().getHudManager();
        if (hud == null || click.button() != 0) return false;
        double mx = click.x(), my = click.y();
        for (int i = hud.getAll().size() - 1; i >= 0; i--) {
            HudElement element = hud.getAll().get(i);
            float w = element.getWidth(client), h = element.getHeight(client);
            if (mx >= element.getX() && mx < element.getX() + w
                    && my >= element.getY() && my < element.getY() + h) {
                selected = element;
                dragging = element;
                dragOffX = mx - element.getX();
                dragOffY = my - element.getY();
                return true;
            }
        }
        selected = null;
        return false;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            float nx = (float) (click.x() - dragOffX);
            float ny = (float) (click.y() - dragOffY);
            nx = Math.round(nx / 5f) * 5f;
            ny = Math.round(ny / 5f) * 5f;
            nx = Math.max(0, Math.min(width - 10, nx));
            ny = Math.max(24, Math.min(height - 10, ny));
            dragging.setPosition(nx, ny);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (selected != null) {
            float step = (input.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1;
            if (keyCode == GLFW.GLFW_KEY_LEFT) { selected.setPosition(selected.getX() - step, selected.getY()); return true; }
            if (keyCode == GLFW.GLFW_KEY_RIGHT) { selected.setPosition(selected.getX() + step, selected.getY()); return true; }
            if (keyCode == GLFW.GLFW_KEY_UP) { selected.setPosition(selected.getX(), selected.getY() - step); return true; }
            if (keyCode == GLFW.GLFW_KEY_DOWN) { selected.setPosition(selected.getX(), selected.getY() + step); return true; }
            if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                selected.setEnabled(!selected.isEnabled());
                return true;
            }
        }
        return super.keyPressed(input);
    }
}
