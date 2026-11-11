package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Elytra;

/** A glide that does not fall fast keeps the fall distance at 1 (Entity.checkFallDistanceAccumulation). */
@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP {

    @Inject(method = "handleFalling", at = @At("HEAD"))
    private void futureold$glideFall(double dy, boolean onGround, CallbackInfo ci) {
        Elytra.serverCheckFall((EntityPlayerMP) (Object) this, dy, onGround);
    }
}
