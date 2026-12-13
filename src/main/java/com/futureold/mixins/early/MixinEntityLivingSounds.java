package com.futureold.mixins.early;

import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.VanillaSounds;

/** 26.3's ambient sounds of 1.7.10's mobs (entity/VanillaSounds). */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLivingSounds {

    @Shadow
    protected abstract String getLivingSound();

    @Redirect(
        method = "playLivingSound",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;getLivingSound()Ljava/lang/String;"))
    private String futureold$ambient(EntityLiving self) {
        return VanillaSounds.ambient(self, getLivingSound());
    }
}
