package com.futureold.worldgen.world.entity.animal.allay;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Allay} in generation: a woodland mansion's allay in its cell (the data marker "Group of
 * Allays"), kept as its saved tag; the game makes the mod's allay of it (platform/Entities26).
 */
public class Allay extends Mob {

    public Allay(final EntityType<? extends Allay> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
