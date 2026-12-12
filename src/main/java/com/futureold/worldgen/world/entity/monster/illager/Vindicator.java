package com.futureold.worldgen.world.entity.monster.illager;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Vindicator} in generation: a woodland mansion's vindicator (its data marker "Warrior"), kept
 * as its saved tag; the game makes the mod's vindicator of it (platform/Entities26), kept (setPersistenceRequired) and
 * finalised as a structure's (its iron axe).
 */
public class Vindicator extends Mob {

    public Vindicator(final EntityType<? extends Vindicator> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
