package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.config.ConfigManager;
import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import com.zylrex.ui.widget.Slider;
import com.zylrex.ui.widget.Toggle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SettingsScreen extends ZylrexScreen {

    public SettingsScreen(Screen parent) {
        super(Text.literal("Zylrex Settings"), parent);
    }

    @Override
    protected void build() {
        ConfigManager cfg = ZylrexClient.getInstance().getConfigManager();
        DesignSystem d = ds;

        float cx = width / 2f - 140;
        float y = 60;

        Toggle highContrast = new Toggle(d, Boolean.TRUE.equals(cfg.getBoolean("ui.highContrast")));
        highContrast.setBounds(cx + 220, y, 36, 20);
        highContrast.setOnChange(() -> {
            cfg.set("ui.highContrast", highContrast.getValue());
            cfg.save();
            d.applyFromConfig(cfg);
        });
        highContrast.setTooltip("High contrast mode");
        add(highContrast);

        y += 36;
        Toggle reducedMotion = new Toggle(d, Boolean.TRUE.equals(cfg.getBoolean("ui.reducedMotion")));
        reducedMotion.setBounds(cx + 220, y, 36, 20);
        reducedMotion.setOnChange(() -> {
            cfg.set("ui.reducedMotion", reducedMotion.getValue());
            cfg.save();
            d.applyFromConfig(cfg);
        });
        reducedMotion.setTooltip("Reduce UI animations");
        add(reducedMotion);

        y += 36;
        Toggle colorblind = new Toggle(d, Boolean.TRUE.equals(cfg.getBoolean("ui.colorblind")));
        colorblind.setBounds(cx + 220, y, 36, 20);
        colorblind.setOnChange(() -> {
            cfg.set("ui.colorblind", colorblind.getValue());
            cfg.save();
            d.applyFromConfig(cfg);
        });
        colorblind.setTooltip("Colorblind-friendly status colors");
        add(colorblind);

        y += 40;
        Float scale = cfg.getFloat("ui.textScale");
        Slider textScale = new Slider(d, "Text scale", 0.75, 1.5, scale != null ? scale : 1.0);
        textScale.setBounds(cx, y, 260, 36);
        textScale.setOnChange(v -> {
            cfg.set("ui.textScale", v);
            cfg.save();
            d.applyFromConfig(cfg);
        });
        add(textScale);

        y += 50;
        Button done = new Button(d, "Done").primary();
        done.setBounds(cx + 70, y, 120, 28);
        done.setOnClick(this::close);
        add(done);

        Button reset = new Button(d, "Reset UI").compact();
        reset.setBounds(cx + 200, y, 80, 22);
        reset.setOnClick(() -> {
            cfg.set("ui.accent", 0xFF6C5CE7);
            cfg.set("ui.textScale", 1.0);
            cfg.set("ui.highContrast", false);
            cfg.set("ui.reducedMotion", false);
            cfg.set("ui.colorblind", false);
            cfg.save();
            d.applyFromConfig(cfg);
            init();
        });
        reset.setTooltip("Reset UI preferences to defaults");
        add(reset);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float panelW = 320;
        float panelH = 280;
        float px = (width - panelW) / 2f;
        float py = 40;

        Button.fillRound(ctx, px, py, panelW, panelH, ds.radiusLg, ds.panel);
        Button.drawRoundBorder(ctx, px, py, panelW, panelH, ds.radiusLg, DesignSystem.withAlpha(ds.border, 0.4f));

        ctx.drawText(client.textRenderer, "Settings", (int) (px + 20), (int) (py + 16), ds.textPrimary, false);
        ctx.drawText(client.textRenderer, "Appearance & accessibility", (int) (px + 20), (int) (py + 32), ds.textSecondary, false);

        float lx = px + 20;
        float y = 60;
        ctx.drawText(client.textRenderer, "High contrast", (int) lx, (int) (y + 4), ds.textPrimary, false);
        y += 36;
        ctx.drawText(client.textRenderer, "Reduced motion", (int) lx, (int) (y + 4), ds.textPrimary, false);
        y += 36;
        ctx.drawText(client.textRenderer, "Colorblind mode", (int) lx, (int) (y + 4), ds.textPrimary, false);

        int accent = ds.accent;
        Button.fillRound(ctx, px + panelW - 48, py + 16, 24, 24, 6, accent);
    }
}
