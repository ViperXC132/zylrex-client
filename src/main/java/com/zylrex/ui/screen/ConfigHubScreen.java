package com.zylrex.ui.screen;

import com.zylrex.ui.widget.Button;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ConfigHubScreen extends ZylrexScreen {
    public ConfigHubScreen(Screen parent) {
        super(Text.literal("Zylrex Hub"), parent);
    }

    @Override
    protected void build() {
        int center = width / 2;
        int y = Math.max(72, height / 2 - 72);
        addNavigationButton("Settings", center - 110, y, () -> client.setScreen(new SettingsScreen(this)));
        addNavigationButton("Modules", center + 10, y, () -> client.setScreen(new ModsScreen(this)));
        y += 38;
        addNavigationButton("HUD Editor", center - 110, y, () -> client.setScreen(new HudEditorScreen(this)));
        addNavigationButton("Accounts", center + 10, y, () -> client.setScreen(new AccountsScreen(this)));
        Button back = new Button(ds, "Back").compact();
        back.setBounds(center - 50, y + 48, 100, 24);
        back.setOnClick(this::close);
        add(back);
    }

    private void addNavigationButton(String label, int x, int y, Runnable action) {
        Button button = new Button(ds, label).primary();
        button.setBounds(x, y, 100, 28);
        button.setOnClick(action);
        add(button);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int panelWidth = 260, panelHeight = 210;
        int x = (width - panelWidth) / 2, y = (height - panelHeight) / 2;
        Button.fillRound(ctx, x, y, panelWidth, panelHeight, ds.radiusLg, ds.panel);
        Button.drawRoundBorder(ctx, x, y, panelWidth, panelHeight, ds.radiusLg, ds.border);
        ctx.drawText(client.textRenderer, "ZYLREX CONTROL HUB", x + 20, y + 18, ds.accent, false);
        ctx.drawText(client.textRenderer, "Manage your client", x + 20, y + 36, ds.textSecondary, false);
    }
}
