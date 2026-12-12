package com.futureold.worldgen.world.entity.animal.feline;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Cat} in generation: the swamp hut's cat, kept as its saved tag; the game makes the mod's cat of
 * it (platform/Entities26: its finalizeSpawn gives the variant, black in a swamp hut).
 */
public class Cat extends Mob {

    public Cat(final EntityType<? extends Cat> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
