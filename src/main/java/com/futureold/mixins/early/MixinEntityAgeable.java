package com.futureold.mixins.early;

import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.AgeLock;

/**
 * AgeableMob's age lock (the golden dandelion's, entity/AgeLock): a locked baby doesn't grow up (canAgeUp), kept as
 * "AgeLocked".
 */
@Mixin(EntityAgeable.class)
public abstract class MixinEntityAgeable implements AgeLock.Lockable {

    /**
     * A chicken's, a pig's and a cow's baby size is 26.3's BABY_DIMENSIONS, not half the adult's (entity/Chickens,
     * entity/Pigs, entity/Cows).
     */
    @Inject(method = "setScaleForAge", at = @At("HEAD"), cancellable = true)
    private void futureold$chickenSize(boolean child, CallbackInfo ci) {
        if ((Object) this instanceof EntityChicken) {
            com.futureold.entity.Chickens.resize((EntityChicken) (Object) this, child);
            ci.cancel();
        } else if ((Object) this instanceof net.minecraft.entity.passive.EntityPig) {
            com.futureold.entity.Pigs.resize((net.minecraft.entity.passive.EntityPig) (Object) this, child);
            ci.cancel();
        } else if ((Object) this instanceof net.minecraft.entity.passive.EntityCow) {
            // a cow's and a mooshroom's, and their adult's 26.3 size (entity/Cows)
            com.futureold.entity.Cows.resize((net.minecraft.entity.passive.EntityCow) (Object) this, child);
            ci.cancel();
        }
    }

    /** A villager's size is 26.3's EntityTypes' (0.6 by 1.95) and BABY_DIMENSIONS (0.49 by 0.98) (entity/Villagers). */
    @Inject(method = "setScale", at = @At("HEAD"), cancellable = true)
    private void futureold$villagerSize(float scale, CallbackInfo ci) {
        if ((Object) this instanceof net.minecraft.entity.passive.EntityVillager) {
            // asleep it keeps its sleeping size (0.2): a baby's or a parent's age counting each tick set it back
            if (!com.futureold.entity.Villagers.isSleeping((net.minecraft.entity.Entity) (Object) this)) {
                com.futureold.entity.Villagers
                    .resize((net.minecraft.entity.passive.EntityVillager) (Object) this, scale < 1.0F);
            }
            ci.cancel();
        }
    }


    @Unique
    private boolean futureold$ageLocked;

    @Override
    public boolean futureold$isAgeLocked() {
        return this.futureold$ageLocked;
    }

    @Override
    public void futureold$setAgeLocked(boolean locked) {
        this.futureold$ageLocked = locked;
    }

    /** A locked baby's age read one less, so that it stays (onLivingUpdate adds one to a baby's). */
    @Redirect(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityAgeable;getGrowingAge()I"))
    private int futureold$lockedAge(EntityAgeable self) {
        int age = self.getGrowingAge();
        return age < 0 && this.futureold$ageLocked ? age - 1 : age;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void futureold$write(NBTTagCompound tag, CallbackInfo ci) {
        tag.setBoolean("AgeLocked", this.futureold$ageLocked);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void futureold$read(NBTTagCompound tag, CallbackInfo ci) {
        this.futureold$ageLocked = tag.getBoolean("AgeLocked");
    }
}
