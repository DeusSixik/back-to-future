package com.futureold.mixins.early;

import net.minecraft.block.BlockSoulSand;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.item.SoulSpeed;

/**
 * Soul sand's slowing (its speed factor 0.4) does not hold one of movement efficiency 1: Soul Speed on
 * (LivingEntity.getBlockSpeedFactor lerps to 1 by it; item/SoulSpeed).
 */
@Mixin(BlockSoulSand.class)
public abstract class MixinBlockSoulSand {

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    private void futureold$soulSpeed(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        if (SoulSpeed.efficient(entity)) {
            ci.cancel();
        }
    }
}
