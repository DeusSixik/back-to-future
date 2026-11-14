package com.futureold.mixins.early;

import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityAreaEffectCloud;
import com.futureold.entity.PotionEffects26;

/**
 * Creeper.explodeCreeper after the explosion: spawnLingeringCloud (a cloud of its effects, radius 2.5 shrinking to 0
 * over 300 ticks, 0.5 less each use, 10 ticks' wait, a quarter of their time) and triggerOnDeathMobEffects(KILLED)
 * (entity/PotionEffects26).
 */
@Mixin(EntityCreeper.class)
public abstract class MixinEntityCreeper {

    @Inject(method = "func_146077_cc", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityCreeper;setDead()V"))
    private void futureold$explode(CallbackInfo ci) {
        EntityCreeper self = (EntityCreeper) (Object) this;
        java.util.Collection<?> effects = self.getActivePotionEffects();
        if (!effects.isEmpty()) {
            EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(self.worldObj, self.posX, self.posY, self.posZ);
            cloud.setRadius(2.5F);
            cloud.setRadiusOnUse(-0.5F);
            cloud.setWaitTime(10);
            cloud.setDuration(300);
            cloud.setPotionDurationScale(0.25F);
            cloud.setRadiusPerTick(-2.5F / 300);
            for (Object o : effects) {
                cloud.addEffect(new PotionEffect((PotionEffect) o));
            }
            self.worldObj.spawnEntityInWorld(cloud);
        }
        PotionEffects26.onKilled(self);
    }
}
