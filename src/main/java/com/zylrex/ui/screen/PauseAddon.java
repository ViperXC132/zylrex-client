package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;

public final class PauseAddon {

    private static long sessionStart = System.currentTimeMillis();

    private PauseAddon() {}

    public static void onJoinWorld() {
        sessionStart = System.currentTimeMillis();
    }

    public static void render(DrawContext ctx, Screen screen) {
        if (!(screen instanceof GameMenuScreen)) return;
        ZylrexClient z = ZylrexClient.getInstance();
        if (z == null || !z.isInitialized()) return;
        DesignSystem ds = z.getDesignSystem();
        MinecraftClient c = MinecraftClient.getInstance();

        long sec = (System.currentTimeMillis() - sessionStart) / 1000;
        String time = String.format("%d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60);
        int fps = c.getCurrentFps();
        String world = c.world != null ? c.world.getRegistryKey().getValue().toString() : "-";

        int y = screen.height - 48;
        ctx.fill(8, y - 4, 280, screen.height - 8, DesignSystem.withAlpha(ds.panel, 0.85f));
        ctx.drawText(c.textRenderer, "Zylrex · Session " + time + " · " + fps + " FPS", 14, y, ds.textPrimary, false);
        ctx.drawText(c.textRenderer, world + "  |  C Config  H HUD Editor  M Modules", 14, y + 12, ds.textSecondary, false);
    }

    public static boolean key(Screen screen, int keyCode) {
        if (!(screen instanceof GameMenuScreen)) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_C) {
            client.setScreen(new ConfigHubScreen(screen));
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_H) {
            client.setScreen(new HudEditorScreen(screen));
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_M) {
            client.setScreen(new ModsScreen(screen));
            return true;
        }
        return false;
    }
}
