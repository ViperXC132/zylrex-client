package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;

public final class TitleAddon {

    private TitleAddon() {}

    public static void renderOverlay(DrawContext ctx, Screen screen, int mouseX, int mouseY, float delta) {
        if (!(screen instanceof TitleScreen)) return;
        ZylrexClient z = ZylrexClient.getInstance();
        if (z == null || !z.isInitialized()) return;
        DesignSystem ds = z.getDesignSystem();

        int w = screen.width;
        ctx.fill(0, 0, w, 22, DesignSystem.withAlpha(ds.panel, 0.9f));
        ctx.drawText(MinecraftClient.getInstance().textRenderer,
                "Zylrex Client " + ZylrexClient.VERSION,
                8, 7, ds.accent, false);
        ctx.drawText(MinecraftClient.getInstance().textRenderer,
                "Config  [C]   Modules  [M]",
                w - 160, 7, ds.textSecondary, false);
    }

    public static boolean handleKey(Screen screen, int keyCode) {
        if (!(screen instanceof TitleScreen)) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_C) {
            client.setScreen(new ConfigHubScreen(screen));
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_M) {
            client.setScreen(new ModsScreen(screen));
            return true;
        }
        return false;
    }
}
