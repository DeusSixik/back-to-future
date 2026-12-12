package com.futureold.worldgen.world.entity.monster;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Shulker} in generation: an End city's sentry (its data marker "Sentry"), kept as its saved tag;
 * the game makes the mod's shulker of it (platform/Entities26). 26.3 adds it without finalizeSpawn.
 */
public class Shulker extends Mob {

    public Shulker(final EntityType<? extends Shulker> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
