package com.zylrex.modules;

import com.zylrex.core.Module;

public class ZoomModule extends Module {

    private float targetFovMul = 0.35f;
    private float currentMul = 1f;
    private boolean zooming;

    public ZoomModule() {
        super("zoom", "Zoom", "Hold to zoom in smoothly", Category.RENDER);
    }

    public void setZooming(boolean z) {
        this.zooming = z;
    }

    public boolean isZooming() {
        return zooming && isEnabled();
    }

    public float getFovMultiplier() {
        return currentMul;
    }

    @Override
    public void onTick() {
        float target = (zooming && isEnabled()) ? targetFovMul : 1f;
        currentMul += (target - currentMul) * 0.25f;
        if (Math.abs(currentMul - target) < 0.001f) currentMul = target;
    }

    @Override
    protected void onDisable() {
        zooming = false;
        currentMul = 1f;
    }

    public void setTargetMultiplier(float m) {
        this.targetFovMul = Math.max(0.1f, Math.min(1f, m));
    }
}
