package com.zylrex.mixin;

import com.zylrex.ZylrexClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void zylrex$renderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        ZylrexClient z = ZylrexClient.getInstance();
        if (z == null || !z.isInitialized() || z.getHudManager() == null) return;
        try {
            z.getHudManager().render(context, tickCounter.getTickProgress(false));
        } catch (Throwable t) {
            ZylrexClient.LOGGER.error("HUD render failed", t);
        }
    }
}
