package com.zylrex.ui.screen;

import com.zylrex.accounts.AccountManager;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AccountsScreen extends ZylrexScreen {

    private final AccountManager accounts = new AccountManager();

    public AccountsScreen(Screen parent) {
        super(Text.literal("Accounts"), parent);
        accounts.load();
    }

    @Override
    protected void build() {
        Button refresh = new Button(ds, "Refresh").compact();
        refresh.setBounds(16, 12, 70, 22);
        refresh.setOnClick(() -> { accounts.load(); init(); });
        add(refresh);

        Button back = new Button(ds, "Back").compact();
        back.setBounds(width - 90, 12, 70, 22);
        back.setOnClick(this::close);
        add(back);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Button.fillRound(ctx, 8, 40, width - 16, height - 48, ds.radiusMd, ds.panel);
        ctx.drawText(client.textRenderer, "Accounts (from Zylrex Launcher)", 20, 20, ds.textPrimary, false);

        if (accounts.getError() != null) {
            ctx.drawText(client.textRenderer, accounts.getError(), 24, 56, ds.warning, false);
            ctx.drawText(client.textRenderer, "Expected: %APPDATA%\\com.zylrex.launcher\\accounts.json", 24, 72, ds.textSecondary, false);
            return;
        }
        if (accounts.getAccounts().isEmpty()) {
            ctx.drawText(client.textRenderer, "No accounts found", 24, 56, ds.textSecondary, false);
            return;
        }
        float y = 56;
        for (AccountManager.Account a : accounts.getAccounts()) {
            boolean active = a.name().equals(accounts.getActiveName());
            int col = a.expired() ? ds.error : (active ? ds.accent : ds.textPrimary);
            String line = a.name() + "  ·  " + a.type() + (a.expired() ? "  (expired)" : "") + (active ? "  <- active" : "");
            ctx.drawText(client.textRenderer, line, 24, (int) y, col, false);
            if (a.uuid() != null && a.uuid().length() > 8) {
                ctx.drawText(client.textRenderer, a.uuid().substring(0, 8) + "...", width - 120, (int) y, ds.textDisabled, false);
            }
            y += 18;
        }
        ctx.drawText(client.textRenderer, "Tokens are never logged or shown.", 24, height - 28, ds.textSecondary, false);
    }
}
