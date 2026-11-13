package com.futureold.mixins.early;

import java.util.List;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.PortalPassengers;

/**
 * Entity.teleportCrossDimension of a vehicle: its passengers off first (ejectPassengers), then with it to the other
 * dimension and on it again there (entity/PortalPassengers); not out of the End with a player on it (canTeleport).
 * A player's travel is EntityPlayerMP's own. While it travels, its old self in the new world is no duplicate of its
 * copy (entity/DuplicateGuard). Its portal cooldown is its first passenger's when that is a player
 * (getDimensionChangingDelay: 10, not 300).
 */
@Mixin(Entity.class)
public abstract class MixinEntityPortal {

    @Unique
    private List<Entity> futureold$passengers;

    /**
     * Not 26.3's (a vehicle's portal time is 0 there): while a player is its first passenger it waits in a nether
     * portal the player's time (80 ticks, none in creative), the player seeing the portal (client/RiddenPortalEffect).
     */
    @Inject(method = "getMaxInPortalTime", at = @At("HEAD"), cancellable = true)
    private void futureold$riderPortalTime(CallbackInfoReturnable<Integer> cir) {
        Entity first = ((Entity) (Object) this).riddenByEntity;
        if (first instanceof net.minecraft.entity.player.EntityPlayer) {
            cir.setReturnValue(first.getMaxInPortalTime());
        }
    }

    /** getDimensionChangingDelay: a player's (10) while a player is its first passenger, else 300. */
    @Inject(method = "getPortalCooldown", at = @At("HEAD"), cancellable = true)
    private void futureold$riderCooldown(CallbackInfoReturnable<Integer> cir) {
        Entity first = ((Entity) (Object) this).riddenByEntity;
        if (first instanceof net.minecraft.entity.player.EntityPlayer) {
            cir.setReturnValue(first.getPortalCooldown());
        }
    }

    @Inject(method = "travelToDimension", at = @At("HEAD"), cancellable = true)
    private void futureold$eject(int dimension, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self.worldObj.isRemote || self.isDead) {
            return;
        }
        if (!PortalPassengers.canTravel(self, dimension)) {
            ci.cancel();
            return;
        }
        PortalPassengers.startTravel(self);
        this.futureold$passengers = PortalPassengers.eject(self);
    }

    @Inject(method = "travelToDimension", at = @At("RETURN"))
    private void futureold$carry(int dimension, CallbackInfo ci) {
        PortalPassengers.endTravel((Entity) (Object) this);
        List<Entity> passengers = this.futureold$passengers;
        this.futureold$passengers = null;
        if (passengers != null && !passengers.isEmpty()) {
            PortalPassengers.carry((Entity) (Object) this, passengers, dimension);
        }
    }
}
