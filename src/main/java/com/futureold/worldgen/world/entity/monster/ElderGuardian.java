package com.futureold.worldgen.world.entity.monster;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.entity.Mob;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code ElderGuardian} in generation: an ocean monument's elder guardian, kept as its saved tag; the
 * game makes the mod's elder guardian of it (platform/Entities26), which keeps itself (setPersistenceRequired) and
 * takes its home where it stands (home_pos, home_radius 16), as 26.3's.
 */
public class ElderGuardian extends Mob {

    public ElderGuardian(final EntityType<? extends ElderGuardian> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }

    /** 26.3's: the game's mob is made with full health. */
    public float getMaxHealth() {
        return 80.0F;
    }

    public void heal(final float amount) {}

    public BlockPos blockPosition() {
        return BlockPos.containing(this.getX(), this.getY(), this.getZ());
    }
}
