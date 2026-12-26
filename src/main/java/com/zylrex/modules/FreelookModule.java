package com.zylrex.modules;

import com.zylrex.core.Module;

public class FreelookModule extends Module {

    private boolean active;
    private float cameraYaw;
    private float cameraPitch;
    private float playerYaw;
    private float playerPitch;

    public FreelookModule() {
        super("freelook", "Freelook", "Look around without turning your body", Category.RENDER);
    }

    public void setActive(boolean a) {
        if (a && !active) {
            active = true;
        } else if (!a) {
            active = false;
        }
    }

    public boolean isActive() {
        return active && isEnabled();
    }

    public float getCameraYaw() { return cameraYaw; }
    public float getCameraPitch() { return cameraPitch; }

    public void setCameraAngles(float yaw, float pitch) {
        this.cameraYaw = yaw;
        this.cameraPitch = Math.max(-90f, Math.min(90f, pitch));
    }

    public void storePlayerAngles(float yaw, float pitch) {
        this.playerYaw = yaw;
        this.playerPitch = pitch;
        if (!active) {
            this.cameraYaw = yaw;
            this.cameraPitch = pitch;
        }
    }

    public float getPlayerYaw() { return playerYaw; }
    public float getPlayerPitch() { return playerPitch; }

    @Override
    protected void onDisable() {
        active = false;
    }
}
