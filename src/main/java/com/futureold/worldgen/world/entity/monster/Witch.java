package com.futureold.worldgen.world.entity.monster;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Witch} in generation: the swamp hut's witch, kept as its saved tag; the game makes 1.7.10's
 * witch of it (platform/Entities26).
 */
public class Witch extends Mob {

    public Witch(final EntityType<? extends Witch> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
