package com.futureold.item;

import net.minecraft.world.World;

import com.futureold.FutureOld;

/**
 * 26.3's level event 1505 (PARTICLES_AND_SOUND_PLANT_GROWTH): bone meal that took, by a player, a dispenser or a
 * farmer, shows 1.7.10's growth particles (its event 2005, which the mod also uses for particles alone: the composter,
 * the bee, the turtle egg) and sounds item.bone_meal.use at the block's middle.
 */
public final class BoneMealSounds {

    private BoneMealSounds() {}

    public static void grown(World world, int event, int x, int y, int z, int data) {
        world.playAuxSFX(event, x, y, z, data);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FutureOld.MOD_ID + ":item.bone_meal.use", 1.0F, 1.0F);
    }
}
