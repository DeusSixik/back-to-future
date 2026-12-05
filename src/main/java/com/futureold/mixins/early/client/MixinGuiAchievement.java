package com.futureold.mixins.early.client;

import net.minecraft.client.gui.achievement.GuiAchievement;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.advancement.Toasts;

/** 26.3's toasts drawn in place of 1.7.10's achievement window, which is not (client/advancement/Toasts). */
@Mixin(GuiAchievement.class)
public abstract class MixinGuiAchievement {

    @Inject(method = "func_146254_a", at = @At("HEAD"), cancellable = true)
    private void futureold$toasts(CallbackInfo ci) {
        Toasts.render();
        ci.cancel();
    }
}
