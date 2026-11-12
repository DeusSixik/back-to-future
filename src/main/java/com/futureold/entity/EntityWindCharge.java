package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's WindCharge, the thrown one (item/ItemWindCharge, a dispenser): a burst of radius 1.2 pushing 1.22 times as
 * hard (SimpleExplosionDamageCalculator: no damage; bedrock never in it), small gusts, the wind charge's burst sound.
 * Nothing turns it for its first 5 ticks. Not drawn in its first 2 ticks within 3.5 blocks of the camera (it would
 * hide the thrower's view).
 */
public class EntityWindCharge extends EntityAbstractWindCharge {

    private static final float RADIUS = 1.2F;
    private static final float KNOCKBACK = 1.22F;
    private static final double MIN_CAMERA_DISTANCE_SQUARED = 3.5D * 3.5D;

    private int noDeflectTicks = 5;

    public EntityWindCharge(World world) {
        super(world);
    }

    /** WindCharge(player, level, x, y, z). */
    public EntityWindCharge(World world, Entity owner, double x, double y, double z) {
        super(world, owner, x, y, z);
    }

    /** WindCharge(level, x, y, z, direction): a dispenser's. */
    public EntityWindCharge(World world, double x, double y, double z, double dx, double dy, double dz) {
        super(world, x, y, z, dx, dy, dz);
    }

    /** 26.3's client tracking range 4 chunks, updates every 10 ticks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityWindCharge.class, "wind_charge", 41, mod, 64, 10, true);
    }

    @Override
    protected void tickDeflection() {
        if (this.noDeflectTicks > 0) {
            this.noDeflectTicks--;
        }
    }

    @Override
    protected boolean canDeflect() {
        return this.noDeflectTicks <= 0;
    }

    @Override
    protected void explode(double x, double y, double z) {
        WindCharges.burst(this, x, y, z, RADIUS, KNOCKBACK, false);
    }

    @Override
    public boolean isInRangeToRenderDist(double distanceSq) {
        return (this.ticksExisted >= 2 || distanceSq >= MIN_CAMERA_DISTANCE_SQUARED)
            && super.isInRangeToRenderDist(distanceSq);
    }
}
