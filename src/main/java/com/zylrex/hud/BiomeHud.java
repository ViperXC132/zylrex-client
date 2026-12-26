package com.zylrex.hud;

import com.zylrex.ui.design.DesignSystem;
import com.zylrex.ui.widget.Button;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;

public class BiomeHud extends HudElement {

    public BiomeHud() {
        super("biome", "Biome", "Current biome name");
        setPosition(4, 308);
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, DesignSystem ds, float tickDelta) {
        if (!shouldRender(client) || client.player == null || client.world == null) return;
        RegistryEntry<Biome> b = client.world.getBiome(client.player.getBlockPos());
        String text = b.getKey().map(k -> k.getValue().getPath().replace('_', ' ')).orElse("unknown");
        float px = getX(), py = getY(), pad = getPadding();
        float w = Math.max(getWidth(client), client.textRenderer.getWidth(text) + pad * 2);
        float h = getHeight(client);
        if (hasBackground()) Button.fillRound(ctx, px, py, w, h, 4, DesignSystem.withAlpha(ds.panel, 0.75f));
        ctx.drawText(client.textRenderer, text, (int) (px + pad), (int) (py + pad), resolveColor(ds), hasShadow());
    }

    @Override
    public float getWidth(MinecraftClient c) { return 80; }
    @Override
    public float getHeight(MinecraftClient c) { return 9 + getPadding() * 2; }
}
