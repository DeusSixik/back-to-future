package com.futureold.client;

import net.minecraft.client.particle.EntityAuraFX;
import net.minecraft.world.World;

/**
 * 26.3's dolphin particle (SuspendedTownParticle's DolphinSpeedProvider): 1.7.10's town aura (26.3's
 * SuspendedTownParticle: the generic sprite, its size, a slow drift) colored 0.3, 0.5, 1, of alpha 1 less up to 0.7,
 * living half as long.
 */
public class DolphinSpeedParticle extends EntityAuraFX {

    public DolphinSpeedParticle(World world, double x, double y, double z) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        setRBGColorF(0.3F, 0.5F, 1.0F);
        setAlphaF(1.0F - this.rand.nextFloat() * 0.7F);
        this.particleMaxAge /= 2;
    }
}
