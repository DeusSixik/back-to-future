package com.futureold.mixins.early;

import net.minecraft.block.BlockEndPortal;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityBoatSeat;

/**
 * EndPortalBlock.entityInside: canUsePortal(false) - a vehicle with its passengers goes too (1.7.10's lets in only
 * what neither rides nor is ridden; entity/PortalPassengers carries them).
 */
@Mixin(BlockEndPortal.class)
public abstract class MixinBlockEndPortal {

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    private void futureold$vehicle(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        if (!world.isRemote && entity.ridingEntity == null
            && entity.riddenByEntity != null
            && !(entity instanceof EntityBoatSeat)) {
            entity.travelToDimension(1);
            ci.cancel();
        }
    }
}
