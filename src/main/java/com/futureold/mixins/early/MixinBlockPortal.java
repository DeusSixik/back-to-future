package com.futureold.mixins.early;

import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityBoatSeat;

/**
 * NetherPortalBlock.entityInside: canUsePortal(false) - what is not a passenger goes in, a vehicle with its
 * passengers too (1.7.10's lets in only what has none; entity/PortalPassengers carries them).
 */
@Mixin(BlockPortal.class)
public abstract class MixinBlockPortal {

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    private void futureold$vehicle(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        if (entity.ridingEntity == null && entity.riddenByEntity != null && !(entity instanceof EntityBoatSeat)) {
            entity.setInPortal();
            ci.cancel();
        }
    }
}
