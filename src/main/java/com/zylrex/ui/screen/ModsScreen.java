package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.core.Module;
import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import com.zylrex.ui.widget.Toggle;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class ModsScreen extends ZylrexScreen {
    private Module.Category selected = Module.Category.RENDER;
    private final List<Toggle> toggles = new ArrayList<>();

    public ModsScreen(Screen parent) {
        super(Text.literal("Modules"), parent);
    }

    @Override
    protected void build() {
        toggles.clear();
        var registry = ZylrexClient.getInstance() == null
                ? null : ZylrexClient.getInstance().getModuleRegistry();
        if (registry == null) return;

        int rowY = 62;
        int toggleX = Math.max(156, width - 64);
        for (Module module : registry.getByCategory(selected)) {
            Toggle toggle = new Toggle(ds, module.isEnabled());
            toggle.setBounds(toggleX, rowY + 5, 36, 20);
            toggle.setOnChange(() -> module.setEnabled(toggle.getValue()));
            toggle.setTooltip(module.getDescription());
            add(toggle);
            toggles.add(toggle);
            rowY += 48;
        }

        Button back = new Button(ds, "Back").compact();
        back.setBounds(16, height - 34, 84, 22);
        back.setOnClick(this::close);
        add(back);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int sidebarW = Math.max(112, Math.min(148, width / 4));
        int left = 10;
        int top = 10;
        int panelX = left + sidebarW + 8;
        int panelW = Math.max(120, width - panelX - 10);
        int panelH = Math.max(80, height - 20);

        Button.fillRound(ctx, left, top, sidebarW, panelH, ds.radiusLg, ds.panel);
        Button.drawRoundBorder(ctx, left, top, sidebarW, panelH, ds.radiusLg, ds.border);
        Button.fillRound(ctx, panelX, top, panelW, panelH, ds.radiusLg, ds.panel);
        Button.drawRoundBorder(ctx, panelX, top, panelW, panelH, ds.radiusLg, ds.border);

        ctx.drawText(client.textRenderer, "ZYLREX", left + 12, top + 12, ds.accent, false);
        ctx.drawText(client.textRenderer, "MODULES", panelX + 14, top + 12, ds.accent, false);
        ctx.drawText(client.textRenderer, selected.getDisplayName(),
                panelX + 14, top + 29, ds.textPrimary, false);

        int categoryY = top + 48;
        for (Module.Category category : Module.Category.values()) {
            boolean active = category == selected;
            if (active) {
                Button.fillRound(ctx, left + 6, categoryY - 3, sidebarW - 12, 17,
                        ds.radiusSm, DesignSystem.withAlpha(ds.accent, 0.20f));
            }
            ctx.drawText(client.textRenderer, category.getDisplayName(),
                    left + 14, categoryY, active ? ds.textPrimary : ds.textSecondary, false);
            categoryY += 22;
        }

        var registry = ZylrexClient.getInstance() == null
                ? null : ZylrexClient.getInstance().getModuleRegistry();
        if (registry == null) return;

        List<Module> modules = new ArrayList<>(registry.getByCategory(selected));
        if (modules.isEmpty()) {
            ctx.drawText(client.textRenderer, "No modules in this category",
                    panelX + 14, top + 62, ds.textSecondary, false);
            return;
        }

        int rowY = top + 54;
        int textMax = Math.max(40, panelW - 82);
        for (Module module : modules) {
            int rowH = 42;
            Button.fillRound(ctx, panelX + 8, rowY, panelW - 16, rowH,
                    ds.radiusMd, DesignSystem.withAlpha(ds.background, 0.78f));
            ctx.drawText(client.textRenderer, module.getName(),
                    panelX + 18, rowY + 7, ds.textPrimary, false);
            String description = module.getDescription();
            while (client.textRenderer.getWidth(description) > textMax && description.length() > 4) {
                description = description.substring(0, description.length() - 2);
            }
            if (!description.equals(module.getDescription())) description += "…";
            ctx.drawText(client.textRenderer, description,
                    panelX + 18, rowY + 22, ds.textSecondary, false);
            rowY += 48;
        }

        ctx.drawText(client.textRenderer, modules.size() + " available",
                panelX + 14, height - 24, ds.textDisabled, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int sidebarW = Math.max(112, Math.min(148, width / 4));
        if (mx >= 10 && mx <= 10 + sidebarW && my >= 55) {
            int categoryIndex = (int) ((my - 55) / 22);
            Module.Category[] categories = Module.Category.values();
            if (categoryIndex >= 0 && categoryIndex < categories.length) {
                selected = categories[categoryIndex];
                clearAndInit();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
