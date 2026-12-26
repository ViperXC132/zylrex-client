package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;

public class KeystrokesHud extends HudElement {

    private static final float KEY = 18f;
    private static final float GAP = 2f;

    public KeystrokesHud() {
        super("keystrokes", "Keystrokes", "WASD, space and mouse buttons");
        setPosition(4, 40);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.options == null) return;
        GameOptions o = client.options;
        float px = getX(), py = getY();

        drawKey(ctx, ds, px + KEY + GAP, py, "W", o.forwardKey.isPressed());
        drawKey(ctx, ds, px, py + KEY + GAP, "A", o.leftKey.isPressed());
        drawKey(ctx, ds, px + KEY + GAP, py + KEY + GAP, "S", o.backKey.isPressed());
        drawKey(ctx, ds, px + 2 * (KEY + GAP), py + KEY + GAP, "D", o.rightKey.isPressed());
        drawKey(ctx, ds, px, py + 2 * (KEY + GAP), "--", o.jumpKey.isPressed(), KEY * 3 + GAP * 2, KEY);
        boolean lmb = isMouseDown(client, 0);
        boolean rmb = isMouseDown(client, 1);
        drawKey(ctx, ds, px, py + 3 * (KEY + GAP), "LMB", lmb, KEY * 1.5f + GAP, KEY);
        drawKey(ctx, ds, px + KEY * 1.5f + GAP * 2, py + 3 * (KEY + GAP), "RMB", rmb, KEY * 1.5f + GAP, KEY);
    }

    private boolean isMouseDown(MinecraftClient client, int button) {
        long handle = client.getWindow().getHandle();
        return org.lwjgl.glfw.GLFW.glfwGetMouseButton(handle, button) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
    }

    private void drawKey(DrawContext ctx, DesignSystem ds, float x, float y, String label, boolean down) {
        drawKey(ctx, ds, x, y, label, down, KEY, KEY);
    }

    private void drawKey(DrawContext ctx, DesignSystem ds, float x, float y, String label, boolean down, float w, float h) {
        int bg = down ? DesignSystem.withAlpha(ds.accent, 0.85f) : DesignSystem.withAlpha(ds.panel, 0.8f);
        Button.fillRound(ctx, x, y, w, h, 3, bg);
        var tr = MinecraftClient.getInstance().textRenderer;
        int tw = tr.getWidth(label);
        ctx.drawText(tr, label, (int) (x + (w - tw) / 2), (int) (y + (h - 8) / 2), 0xFFFFFFFF, false);
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return 3 * KEY + 2 * GAP;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 4 * KEY + 3 * GAP;
    }
}
