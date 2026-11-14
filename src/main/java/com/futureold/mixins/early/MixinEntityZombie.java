package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityZombieVillager;
import com.futureold.entity.Villagers;

/**
 * Zombie.killedEntity of 1.7.10's zombies and zombified piglins: a villager they kill becomes 26.3's zombie villager
 * with its data (entity/EntityZombieVillager), not 1.7.10's; another mod's villager as 1.7.10 does.
 */
@Mixin(EntityZombie.class)
public abstract class MixinEntityZombie {

    @Inject(method = "onKillEntity", at = @At("HEAD"), cancellable = true)
    private void futureold$killedVillager(EntityLivingBase entity, CallbackInfo ci) {
        if (entity instanceof EntityVillager && !Villagers.foreign(entity)) {
            EntityZombieVillager.convertVillager((EntityZombie) (Object) this, (EntityVillager) entity);
            ci.cancel();
        }
    }
}
