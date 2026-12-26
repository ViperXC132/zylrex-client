package com.zylrex.modules;

import com.zylrex.core.Module;
import net.minecraft.client.MinecraftClient;

public class ToggleSprintModule extends Module {

    private boolean sticky = true;

    public ToggleSprintModule() {
        super("togglesprint", "Toggle Sprint", "Keep sprinting while moving forward", Category.MOVEMENT);
    }

    public boolean isSticky() { return sticky; }
    public void setSticky(boolean s) { this.sticky = s; }

    @Override
    protected void onDisable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c != null && c.player != null && c.options != null) {
            c.options.sprintKey.setPressed(false);
        }
    }

    @Override
    public void onTick() {
        if (!sticky) return;
        MinecraftClient c = MinecraftClient.getInstance();
        if (c == null || c.player == null || c.options == null) return;
        if (c.player.forwardSpeed > 0.1f) {
            c.player.setSprinting(true);
        }
    }
}
