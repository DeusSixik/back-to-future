package com.futureold.worldgen.world.entity.monster.illager;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Evoker} in generation: a woodland mansion's evoker (its data marker "Mage"), kept as its saved
 * tag; the game makes the mod's evoker of it (platform/Entities26), kept (setPersistenceRequired) and finalised as a
 * structure's.
 */
public class Evoker extends Mob {

    public Evoker(final EntityType<? extends Evoker> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
