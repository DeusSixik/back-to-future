package com.futureold.entity;

import net.minecraft.entity.item.EntityEnderCrystal;

/**
 * What 26.3's EndCrystal adds to 1.7.10's EntityEnderCrystal (MixinEntityEnderCrystal): a beam target (a block, drawn
 * by client/RenderEndCrystal), whether its base shows, and permanent invulnerability (the crystals a respawn puts on
 * the pillars). 1.7.10's crystal stands with its middle (posY) a block over what holds it.
 */
public interface EndCrystal {

    /** The beam target block, or null. */
    int[] futureold$getBeamTarget();

    void futureold$setBeamTarget(int[] target);

    boolean futureold$showsBottom();

    void futureold$setShowBottom(boolean show);

    void futureold$setPermanentlyInvulnerable(boolean invulnerable);

    static EndCrystal of(EntityEnderCrystal crystal) {
        return (EndCrystal) crystal;
    }

    /** A crystal on the block at x, y, z (its middle a block over it), as 1.7.10's pillars put them. */
    static EntityEnderCrystal at(net.minecraft.world.World world, int x, int y, int z, float yaw) {
        EntityEnderCrystal crystal = new EntityEnderCrystal(world);
        crystal.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0.0F);
        return crystal;
    }
}
