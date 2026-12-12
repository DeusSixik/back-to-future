package com.futureold.worldgen.world.entity.monster.zombie;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Drowned} in generation: an ocean ruin's drowned (its data marker), kept as its saved tag; the
 * game makes the mod's drowned of it (platform/Entities26), finalised as a structure's (its trident, shell, baby).
 */
public class Drowned extends Mob {

    public Drowned(final EntityType<? extends Drowned> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }
}
