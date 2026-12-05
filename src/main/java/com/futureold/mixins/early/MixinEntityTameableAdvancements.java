package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.advancement.Triggers;

/** tame_animal (advancement/): a wolf or ocelot of 1.7.10 tamed (its hearts) to its owner. */
@Mixin(EntityTameable.class)
public abstract class MixinEntityTameableAdvancements {

    @Inject(method = "playTameEffect", at = @At("HEAD"))
    private void futureold$tamed(boolean tamed, CallbackInfo ci) {
        EntityTameable self = (EntityTameable) (Object) this;
        if (tamed && !self.worldObj.isRemote) {
            EntityLivingBase owner = self.getOwner();
            if (owner instanceof EntityPlayer) {
                Triggers.entity((EntityPlayer) owner, "tame_animal", "entity", self);
            }
        }
    }
}
