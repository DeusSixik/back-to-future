package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Elytra;

/**
 * A glide that does not fall fast keeps the fall distance at 1 (Entity.checkFallDistanceAccumulation). A move up
 * ends the fall (26.3's handleMovePlayer: movedUpwards, resetFallDistance), which 1.7.10 kept: a player a wind charge
 * throws up out of a fall counts its fall (the mace's smash, fall damage, fall_after_explosion) from the top only.
 */
@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP {

    @Inject(method = "handleFalling", at = @At("HEAD"))
    private void futureold$glideFall(double dy, boolean onGround, CallbackInfo ci) {
        Elytra.serverCheckFall((EntityPlayerMP) (Object) this, dy, onGround);
    }

    @Inject(method = "handleFalling", at = @At("RETURN"))
    private void futureold$movedUp(double dy, boolean onGround, CallbackInfo ci) {
        if (dy > 0.0D) {
            ((EntityPlayerMP) (Object) this).fallDistance = 0.0F;
        }
    }
}
