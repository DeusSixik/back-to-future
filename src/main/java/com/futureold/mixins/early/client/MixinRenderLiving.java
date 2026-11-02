package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.LeashRender;

/** Every mob's leash drawn as 26.3's, from its neck (LeashRender) instead of 1.7.10's point over its back. */
@Mixin(RenderLiving.class)
public abstract class MixinRenderLiving {

    @Inject(method = "func_110827_b", at = @At("HEAD"), cancellable = true)
    private void futureold$leash(EntityLiving entity, double x, double y, double z, float yaw, float partial,
        CallbackInfo ci) {
        LeashRender.render(entity, x, y, z, partial);
        ci.cancel();
    }
}
