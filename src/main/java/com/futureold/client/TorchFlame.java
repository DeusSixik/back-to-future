package com.futureold.client;

import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** 26.3's soul and copper fire flames: vanilla's flame with the torch's own sprite, from the blocks' atlas. */
final class TorchFlame extends EntityFlameFX {

    /** Null while vanilla's constructor sets its sprite from the particles' sheet. */
    private final IIcon icon;

    TorchFlame(World world, double x, double y, double z, IIcon icon) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        this.icon = icon;
        setParticleIcon(icon);
    }

    @Override
    public int getFXLayer() {
        return this.icon != null ? 1 : 0;
    }
}
