package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingHud extends HudElement {

    public PingHud() {
        super("ping", "Ping", "Server latency in ms");
        setPosition(4, 260);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null || client.getNetworkHandler() == null) return;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        int ping = entry != null ? entry.getLatency() : 0;
        String text = ping + " ms";
        int col = ping < 80 ? ds.success : (ping < 150 ? ds.warning : ds.error);
        float px = getX(), py = getY(), pad = getPadding();
        float w = getWidth(client), h = getHeight(client);
        if (hasBackground()) {
            Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        }
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), isChroma() ? resolveColor(ds) : col, hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("999 ms") + getPadding() * 2;
    }

    @Override
    public float getHeight(MinecraftClient client) {
        return 9 + getPadding() * 2;
    }
}
