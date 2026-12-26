package com.zylrex.mixin;

import com.zylrex.ui.screen.PauseAddon;
import com.zylrex.ui.screen.TitleAddon;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Screen owns the inherited input handlers used by both TitleScreen and
 * GameMenuScreen in 1.21.11. Do not extend Screen from a mixin targeting Screen.
 */
@Mixin(Screen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void zylrex$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        TitleAddon.renderOverlay(context, screen, mouseX, mouseY, delta);
        PauseAddon.render(context, screen);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void zylrex$key(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        Screen screen = (Screen) (Object) this;
        int keyCode = input.key();
        if (TitleAddon.handleKey(screen, keyCode) || PauseAddon.key(screen, keyCode)) {
            cir.setReturnValue(true);
        }
    }
}
