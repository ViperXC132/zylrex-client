package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.config.ConfigManager;
import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class FirstLaunchScreen extends ZylrexScreen {

    private int accentIndex = 0;
    private static final int[] ACCENTS = {
            0xFF6C5CE7, 0xFF00CEC9, 0xFFFD79A8, 0xFFFDCB6E, 0xFF0984E3, 0xFF00B894
    };
    private static final String[] ACCENT_NAMES = {
            "Purple", "Cyan", "Pink", "Gold", "Blue", "Green"
    };
    private int hudPreset = 1;

    public FirstLaunchScreen(Screen parent) {
        super(Text.literal("Welcome to Zylrex"), parent);
    }

    public static boolean shouldShow() {
        ConfigManager cfg = ZylrexClient.getInstance() != null
                ? ZylrexClient.getInstance().getConfigManager() : null;
        if (cfg == null) return false;
        Boolean done = cfg.getBoolean("ui.firstLaunchDone");
        return done == null || !done;
    }

    @Override
    protected void build() {
        float cx = width / 2f - 100;

        Button prev = new Button(ds, "<").compact();
        prev.setBounds(cx, 100, 32, 28);
        prev.setOnClick(() -> accentIndex = (accentIndex + ACCENTS.length - 1) % ACCENTS.length);
        add(prev);

        Button next = new Button(ds, ">").compact();
        next.setBounds(cx + 168, 100, 32, 28);
        next.setOnClick(() -> accentIndex = (accentIndex + 1) % ACCENTS.length);
        add(next);

        Button none = new Button(ds, "No HUD").compact();
        none.setBounds(cx - 20, 160, 70, 24);
        none.setOnClick(() -> hudPreset = 0);
        add(none);

        Button min = new Button(ds, "Minimal").compact();
        min.setBounds(cx + 55, 160, 70, 24);
        min.setOnClick(() -> hudPreset = 1);
        add(min);

        Button full = new Button(ds, "Full").compact();
        full.setBounds(cx + 130, 160, 70, 24);
        full.setOnClick(() -> hudPreset = 2);
        add(full);

        Button finish = new Button(ds, "Finish").primary();
        finish.setBounds(cx + 20, 220, 120, 28);
        finish.setOnClick(this::applyAndClose);
        add(finish);

        Button skip = new Button(ds, "Skip").compact();
        skip.setBounds(cx + 150, 220, 60, 28);
        skip.setOnClick(this::skip);
        add(skip);
    }

    private void applyAndClose() {
        ConfigManager cfg = ZylrexClient.getInstance().getConfigManager();
        cfg.set("ui.accent", ACCENTS[accentIndex]);
        cfg.set("ui.firstLaunchDone", true);
        cfg.save();
        ds.applyFromConfig(cfg);
        applyHudPreset();
        close();
    }

    private void skip() {
        ConfigManager cfg = ZylrexClient.getInstance().getConfigManager();
        cfg.set("ui.firstLaunchDone", true);
        cfg.save();
        close();
    }

    private void applyHudPreset() {
        var hud = ZylrexClient.getInstance().getHudManager();
        if (hud == null) return;
        hud.getAll().forEach(h -> h.setEnabled(false));
        if (hudPreset == 1) {
            hud.getAll().stream().filter(h -> h.getId().equals("fps") || h.getId().equals("coords"))
                    .forEach(h -> h.setEnabled(true));
        } else if (hudPreset == 2) {
            hud.getAll().forEach(h -> h.setEnabled(true));
        }
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float pw = 320, ph = 280;
        float px = (width - pw) / 2f, py = 40;
        Button.fillRound(ctx, px, py, pw, ph, ds.radiusLg, ds.panel);
        Button.drawRoundBorder(ctx, px, py, pw, ph, ds.radiusLg, DesignSystem.withAlpha(ds.border, 0.4f));

        ctx.drawText(client.textRenderer, "Welcome to Zylrex", (int) (px + 24), (int) (py + 20), ds.textPrimary, false);
        ctx.drawText(client.textRenderer, "Pick an accent color and HUD preset", (int) (px + 24), (int) (py + 36), ds.textSecondary, false);

        int accent = ACCENTS[accentIndex];
        Button.fillRound(ctx, width / 2f - 24, 100, 48, 28, 8, accent);
        ctx.drawText(client.textRenderer, ACCENT_NAMES[accentIndex], width / 2 - 20, 134, ds.textPrimary, false);

        String preset = hudPreset == 0 ? "None" : (hudPreset == 1 ? "Minimal (FPS+Coords)" : "All HUDs on");
        ctx.drawText(client.textRenderer, "HUD: " + preset, (int) (px + 24), 190, ds.textSecondary, false);
    }
}
