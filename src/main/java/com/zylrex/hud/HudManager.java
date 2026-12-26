package com.zylrex.hud;

import com.zylrex.ZylrexClient;
import com.zylrex.ui.design.DesignSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class HudManager {

    private final List<HudElement> elements = new ArrayList<>();

    public HudManager() {
        register(new FpsHud());
        register(new FpsMinMaxHud());
        register(new CoordsHud());
        register(new CoordsPreciseHud());
        register(new NetherCoordsHud());
        register(new ChunkCoordsHud());
        register(new DirectionHud());
        register(new YawPitchHud());
        register(new SpeedHud());
        register(new SpeedBpsHud());
        register(new KeystrokesHud());
        register(new CpsHud());
        register(new HealthHud());
        register(new HungerHud());
        register(new AirHud());
        register(new XpHud());
        register(new ArmorHud());
        register(new PotionHud());
        register(new HeldDurabilityHud());
        register(new BiomeHud());
        register(new DimensionHud());
        register(new LightLevelHud());
        register(new LookingAtHud());
        register(new GameTimeHud());
        register(new DayHud());
        register(new RealTimeHud());
        register(new SessionTimeHud());
        register(new PingHud());
        register(new TpsHud());
        register(new ServerHud());
        register(new PlayerCountHud());
        register(new EntityCountHud());
        register(new TargetHud());
        register(ItemCountHud.totems());
        register(ItemCountHud.pearls());
        register(ItemCountHud.arrows());
        register(ItemCountHud.xpBottles());
        register(ItemCountHud.goldenApples());
        register(ItemCountHud.crystals());
        register(ItemCountHud.obsidian());
        register(new MemoryHud());
        register(new WatermarkHud());

        // Useful, non-intrusive defaults so the HUD is visible on first launch.
        get("fps").ifPresent(element -> element.setEnabled(true));
        get("coords").ifPresent(element -> element.setEnabled(true));
    }

    public void register(HudElement e) { elements.add(e); }
    public List<HudElement> getAll() { return Collections.unmodifiableList(elements); }
    public Optional<HudElement> get(String id) {
        return elements.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public void render(DrawContext ctx, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        ZylrexClient z = ZylrexClient.getInstance();
        if (z == null || !z.isInitialized() || z.isSafeMode()) return;
        DesignSystem ds = z.getDesignSystem();
        if (ds == null) return;
        for (HudElement e : elements) {
            try {
                if (e.shouldRender(client)) e.render(ctx, client, ds, tickDelta);
            } catch (Throwable t) {
                ZylrexClient.LOGGER.error("HUD '{}' failed – disabled", e.getName(), t);
                e.setEnabled(false);
            }
        }
    }

    public int size() { return elements.size(); }
}
