package com.futureold.mixins.early.client;

import net.minecraft.client.settings.GameSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.ModConfig;
import com.futureold.client.ChunkFade;
import com.futureold.client.SnowyLeaves;

/**
 * 26.3's Chunk Fade Time as an option of the video settings (client/ChunkFade.Option): its value, its caption and its
 * saving (in config/futureold.cfg, with the game's options) — vanilla's switches never see it; so is the switch of
 * Bedrock's snowy leaves (client/SnowyLeaves.Option; its caption is vanilla's "name: ON/OFF").
 */
@Mixin(GameSettings.class)
public abstract class MixinGameSettingsChunkFade {

    @Inject(method = "getOptionFloatValue", at = @At("HEAD"), cancellable = true)
    private void futureold$value(GameSettings.Options option, CallbackInfoReturnable<Float> cir) {
        if (ChunkFade.isOption(option)) {
            cir.setReturnValue(ChunkFade.seconds());
        }
    }

    @Inject(method = "setOptionFloatValue", at = @At("HEAD"), cancellable = true)
    private void futureold$set(GameSettings.Options option, float value, CallbackInfo ci) {
        if (ChunkFade.isOption(option)) {
            ChunkFade.setSeconds(value);
            ci.cancel();
        }
    }

    @Inject(method = "getOptionOrdinalValue", at = @At("HEAD"), cancellable = true)
    private void futureold$switch(GameSettings.Options option, CallbackInfoReturnable<Boolean> cir) {
        if (SnowyLeaves.isOption(option)) {
            cir.setReturnValue(ModConfig.snowyLeaves);
        }
    }

    @Inject(method = "setOptionValue", at = @At("HEAD"), cancellable = true)
    private void futureold$toggle(GameSettings.Options option, int value, CallbackInfo ci) {
        if (SnowyLeaves.isOption(option)) {
            SnowyLeaves.setEnabled(!ModConfig.snowyLeaves);
            ModConfig.saveClient();
            ci.cancel();
        }
    }

    @Inject(method = "getKeyBinding", at = @At("HEAD"), cancellable = true)
    private void futureold$caption(GameSettings.Options option, CallbackInfoReturnable<String> cir) {
        if (ChunkFade.isOption(option)) {
            cir.setReturnValue(ChunkFade.caption(ModConfig.chunkFadeSteps));
        }
    }

    @Inject(method = "saveOptions", at = @At("RETURN"))
    private void futureold$save(CallbackInfo ci) {
        ModConfig.saveClient();
    }
}
