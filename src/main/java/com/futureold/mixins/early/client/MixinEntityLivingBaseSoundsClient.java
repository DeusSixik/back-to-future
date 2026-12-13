package com.futureold.mixins.early.client;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.VanillaSounds;

/**
 * 26.3's hurt and death sounds the client plays of a mob or player it is told was hurt (handleHealthUpdate 2 and 3):
 * entity/VanillaSounds, without the damage, which the client does not know.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBaseSoundsClient {

    @Shadow
    protected abstract String getHurtSound();

    @Shadow
    protected abstract String getDeathSound();

    @Redirect(
        method = "handleHealthUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;getHurtSound()Ljava/lang/String;"))
    private String futureold$hurt(EntityLivingBase self) {
        return VanillaSounds.hurt(self, getHurtSound(), null);
    }

    @Redirect(
        method = "handleHealthUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;getDeathSound()Ljava/lang/String;"))
    private String futureold$death(EntityLivingBase self) {
        return VanillaSounds.death(self, getDeathSound());
    }
}
