package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderEye;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.FutureOld;

/** EyeOfEnder.tick: the eye ending its flight is heard, dropped or shattered. */
@Mixin(EntityEnderEye.class)
public abstract class MixinEntityEnderEye {

    @Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityEnderEye;setDead()V"))
    private void futureold$death(CallbackInfo ci) {
        ((Entity) (Object) this).playSound(FutureOld.MOD_ID + ":entity.ender_eye.death", 1.0F, 1.0F);
    }
}
