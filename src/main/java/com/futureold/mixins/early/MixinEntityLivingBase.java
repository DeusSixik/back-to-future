package com.futureold.mixins.early;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.BlockMilk;
import com.futureold.entity.Elytra;
import com.futureold.entity.Levitation;

/**
 * Air runs out under milk as under water: only the air check of onEntityUpdate (not the water overlay or fog).
 * Levitation (entity/Levitation) in the air: the travel's gravity becomes its lift, and it keeps the fall distance at
 * 0 (LivingEntity.aiStep and travelInAir; where the client has no chunk under it, 1.7.10's fall is kept); a mob's
 * levitation, put on, changed or taken off, goes to the clients that see it, whose travel moves it too.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void futureold$levitationFall(CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (Levitation.of(self) != null) {
            self.fallDistance = 0.0F;
        }
    }

    /** The own player gliding on elytra moves by 26.3's travelFallFlying (entity/Elytra). */
    @Inject(method = "moveEntityWithHeading", at = @At("HEAD"), cancellable = true)
    private void futureold$glide(float strafe, float forward, CallbackInfo ci) {
        if (Elytra.travel((EntityLivingBase) (Object) this)) {
            ci.cancel();
        }
    }

    @ModifyConstant(method = "moveEntityWithHeading", constant = @Constant(doubleValue = 0.08D))
    private double futureold$levitation(double gravity) {
        return Levitation.gravity((EntityLivingBase) (Object) this, gravity);
    }

    @Inject(method = "onNewPotionEffect", at = @At("TAIL"))
    private void futureold$levitationOn(PotionEffect effect, CallbackInfo ci) {
        Levitation.sync((EntityLivingBase) (Object) this, effect, true);
    }

    @Inject(method = "onChangedPotionEffect", at = @At("TAIL"))
    private void futureold$levitationChanged(PotionEffect effect, boolean attributes, CallbackInfo ci) {
        Levitation.sync((EntityLivingBase) (Object) this, effect, true);
    }

    @Inject(method = "onFinishedPotionEffect", at = @At("TAIL"))
    private void futureold$levitationOff(PotionEffect effect, CallbackInfo ci) {
        Levitation.sync((EntityLivingBase) (Object) this, effect, false);
    }

    @Redirect(
        method = "onEntityUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;isInsideOfMaterial(Lnet/minecraft/block/material/Material;)Z"))
    private boolean futureold$underMilk(EntityLivingBase self, Material material) {
        return self.isInsideOfMaterial(material) || material == Material.water && BlockMilk.eyesIn(self);
    }
}
