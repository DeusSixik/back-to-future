package com.futureold.mixins.early.spectator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.spectator.Spectators;

/** A spectator touches no entity: it takes no item, arrow or experience (26.3's Player.aiStep). */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer {

    @Inject(method = "collideWithPlayer", at = @At("HEAD"), cancellable = true)
    private void futureold$spectatorTouchesNone(Entity entity, CallbackInfo ci) {
        if (Spectators.is((EntityPlayer) (Object) this)) {
            ci.cancel();
        }
    }
}
