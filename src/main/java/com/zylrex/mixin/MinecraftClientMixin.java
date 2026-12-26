package com.zylrex.mixin;

import com.zylrex.ZylrexClient;
import com.zylrex.hud.SessionTimeHud;
import com.zylrex.hud.TpsHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {

    @Inject(method = "tick", at = @At("RETURN"))
    private void zylrex$tick(CallbackInfo ci) {
        ZylrexClient z = ZylrexClient.getInstance();
        if (z == null || !z.isInitialized()) return;
        try {
            if (z.getModuleRegistry() != null) z.getModuleRegistry().tickAll();
            TpsHud.onClientTick();
        } catch (Throwable t) {
            ZylrexClient.LOGGER.error("Module tick failed", t);
        }
    }

    @Inject(method = "setWorld", at = @At("TAIL"))
    private void zylrex$setWorld(ClientWorld world, CallbackInfo ci) {
        if (world != null) {
            SessionTimeHud.reset();
            com.zylrex.ui.screen.PauseAddon.onJoinWorld();
        }
    }
}
