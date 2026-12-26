package com.zylrex.mixin;

import com.zylrex.ui.screen.TitleAddon;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks Screen rather than TitleScreen because TitleScreen inherits keyPressed
 * and does not declare that method itself in Minecraft 1.21.11.
 * TitleAddon filters both hooks to the actual title screen.
 */
@Mixin(Screen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) { super(title); }

    @Inject(method = "render", at = @At("RETURN"))
    private void zylrex$overlay(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TitleAddon.renderOverlay(context, this, mouseX, mouseY, delta);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void zylrex$key(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        if (TitleAddon.handleKey(this, input.key())) cir.setReturnValue(true);
    }
}
