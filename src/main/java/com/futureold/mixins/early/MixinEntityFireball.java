package com.futureold.mixins.early;

import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.block.BlockTarget;

/** A target hit by a thrown thing or a fireball learns of it (26.3's onProjectileHit; arrows tell it themselves). */
@Mixin(EntityFireball.class)
public abstract class MixinEntityFireball {

    @Shadow
    protected abstract void onImpact(MovingObjectPosition hit);

    @Redirect(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/EntityFireball;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
    private void futureold$target(EntityFireball self, MovingObjectPosition hit) {
        BlockTarget.projectileHit(self, hit);
        onImpact(hit);
    }
}
