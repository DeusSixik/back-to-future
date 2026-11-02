package com.futureold.mixins.early;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityWolf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Wolf.canBeLeashed: not an angry wolf. */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving {

    @Inject(method = "allowLeashing", at = @At("HEAD"), cancellable = true)
    private void futureold$angryWolf(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof EntityWolf && ((EntityWolf) (Object) this).isAngry()) {
            cir.setReturnValue(false);
        }
    }
}
