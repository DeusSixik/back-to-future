package com.futureold.mixins.early;

import net.minecraft.entity.monster.EntityBlaze;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/** Blaze.aiStep: its crackle is its own sound, not fire's. Its shot (level event 1009) — client/EffectParticles. */
@Mixin(EntityBlaze.class)
public abstract class MixinEntityBlaze {

    @ModifyArg(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"),
        index = 3)
    private String futureold$burn(String name) {
        return FutureOld.MOD_ID + ":entity.blaze.burn";
    }
}
