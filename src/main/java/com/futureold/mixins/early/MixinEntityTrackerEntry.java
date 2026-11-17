package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.projectile.EntityArrow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.EntityThrownTrident;
import com.futureold.entity.ai.AiMob;

/**
 * The mod's mobs are sent to clients once they moved or turned by a step (1/32 of a block, 1/256 of a turn), not 4:
 * slow ones (the frog walks 0.02 a tick) would else move by jerks, 26.3's finer positions keeping them smooth.
 *
 * <p>
 * The thrown trident's first position goes out as an arrow's does: 1.7.10 sends none on the entry's first tick but to
 * arrows, yet takes it as sent, so a trident that hit a block on its first tick (thrown at a wall or the ground near
 * by) stayed for clients where it was thrown, in the air, stopped there by its velocity and in-ground data.
 */
@Mixin(EntityTrackerEntry.class)
public abstract class MixinEntityTrackerEntry {

    @Shadow
    public Entity myEntity;

    @ModifyConstant(method = "sendLocationToAllClients", constant = @Constant(intValue = 4))
    private int futureold$finerSteps(int step) {
        return this.myEntity instanceof AiMob ? 1 : step;
    }

    @Redirect(
        method = "sendLocationToAllClients",
        at = @At(value = "CONSTANT", args = "classValue=net/minecraft/entity/projectile/EntityArrow"))
    private boolean futureold$firstPosition(Object entity, Class<?> type) {
        return entity instanceof EntityArrow || entity instanceof EntityThrownTrident;
    }
}
