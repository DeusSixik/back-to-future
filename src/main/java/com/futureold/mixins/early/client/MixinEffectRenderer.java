package com.futureold.mixins.early.client;

import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.client.ParticleOrder;

/** Each particle drawn either before the water or after it (client/ParticleOrder). */
@Mixin(EffectRenderer.class)
public abstract class MixinEffectRenderer {

    @Redirect(
        method = "renderParticles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/EntityFX;renderParticle(Lnet/minecraft/client/renderer/Tessellator;FFFFFF)V"))
    private void futureold$particle(EntityFX fx, Tessellator t, float partial, float a, float b, float c, float d,
        float e) {
        if (ParticleOrder.shouldRender(fx)) {
            fx.renderParticle(t, partial, a, b, c, d, e);
        }
    }

    @Redirect(
        method = "renderLitParticles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/EntityFX;renderParticle(Lnet/minecraft/client/renderer/Tessellator;FFFFFF)V"))
    private void futureold$litParticle(EntityFX fx, Tessellator t, float partial, float a, float b, float c, float d,
        float e) {
        if (ParticleOrder.shouldRender(fx)) {
            fx.renderParticle(t, partial, a, b, c, d, e);
        }
    }
}
