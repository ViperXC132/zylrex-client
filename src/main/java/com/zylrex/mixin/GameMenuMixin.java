package com.zylrex.mixin;

import com.zylrex.ui.screen.PauseAddon;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuMixin extends Screen {
    protected GameMenuMixin(Text title) { super(title); }

    @Inject(method = "render", at = @At("RETURN"))
    private void zylrex$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        PauseAddon.render(context, this);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void zylrex$key(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        if (PauseAddon.key(this, input.key())) cir.setReturnValue(true);
    }
}
