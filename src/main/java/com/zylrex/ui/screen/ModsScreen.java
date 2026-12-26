package com.zylrex.ui.screen;

import com.zylrex.ZylrexClient;
import com.zylrex.core.Module;
import com.zylrex.ui.widget.Button;
import com.zylrex.ui.widget.Toggle;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ModsScreen extends ZylrexScreen {
    private Module.Category selected = Module.Category.MOVEMENT;
    private final List<Toggle> toggles = new ArrayList<>();

    public ModsScreen(Screen parent) { super(Text.literal("Modules"), parent); }

    @Override
    protected void build() {
        toggles.clear();
        float listX = 140, y = 56;
        var registry = ZylrexClient.getInstance().getModuleRegistry();
        if (registry == null) return;
        for (Module module : registry.getByCategory(selected)) {
            Toggle toggle = new Toggle(ds, module.isEnabled());
            toggle.setBounds(listX + 240, y + 6, 36, 20);
            toggle.setOnChange(() -> module.setEnabled(toggle.getValue()));
            toggle.setTooltip(module.getDescription());
            add(toggle);
            toggles.add(toggle);
            y += 36;
        }
        Button back = new Button(ds, "Back").compact();
        back.setBounds(16, height - 36, 80, 22);
        back.setOnClick(this::close);
        add(back);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Button.fillRound(ctx, 8, 8, 120, height - 16, ds.radiusMd, ds.panel);
        ctx.drawText(client.textRenderer, "Modules", 20, 20, ds.textPrimary, false);
        float sy = 48;
        for (Module.Category category : Module.Category.values()) {
            boolean isSelected = category == selected;
            ctx.drawText(client.textRenderer, category.getDisplayName(), 20, (int) sy,
                    isSelected ? ds.accent : ds.textSecondary, false);
            if (isSelected) ctx.fill(12, (int) sy - 2, 14, (int) sy + 10, ds.accent);
            sy += 18;
        }
        Button.fillRound(ctx, 136, 8, width - 144, height - 16, ds.radiusMd, ds.panel);
        ctx.drawText(client.textRenderer, selected.getDisplayName(), 152, 20, ds.textPrimary, false);
        float y = 56;
        var registry = ZylrexClient.getInstance().getModuleRegistry();
        if (registry == null) return;
        for (Module module : registry.getByCategory(selected)) {
            ctx.drawText(client.textRenderer, module.getName(), 152, (int) (y + 8), ds.textPrimary, false);
            ctx.drawText(client.textRenderer, module.getDescription(), 152, (int) (y + 20), ds.textSecondary, false);
            y += 36;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (mx >= 8 && mx <= 128 && my >= 48) {
            float sy = 48;
            for (Module.Category category : Module.Category.values()) {
                if (my >= sy && my < sy + 18) {
                    selected = category;
                    clearAndInit();
                    return true;
                }
                sy += 18;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private void clearAndInit() {
        clearChildren();
        init();
    }
}
