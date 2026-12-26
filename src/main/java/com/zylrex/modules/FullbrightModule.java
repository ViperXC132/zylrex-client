package com.zylrex.modules;

import com.zylrex.core.Module;
import net.minecraft.client.MinecraftClient;

public class FullbrightModule extends Module {

    private double previousGamma = 1.0;

    public FullbrightModule() {
        super("fullbright", "Fullbright", "Maximum brightness", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c != null && c.options != null) {
            previousGamma = c.options.getGamma().getValue();
            c.options.getGamma().setValue(16.0);
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c != null && c.options != null) {
            c.options.getGamma().setValue(previousGamma);
        }
    }
}
