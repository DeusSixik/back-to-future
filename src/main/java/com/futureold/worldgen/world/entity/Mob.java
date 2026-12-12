package com.futureold.worldgen.world.entity;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.DifficultyInstance;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code Mob} in generation: a structure's mob. Its {@link #finalizeSpawn} (a villager's type by the
 * biome, a cat's variant...) is the game's mob's: the saved tag says it is to be done
 * ({@value #FINALIZE_TAG}; platform/Entities26).
 */
public class Mob extends Entity {

    /** The saved tag's mark of a mob to be finalised as a structure's (the mod's, not 26.3's). */
    public static final String FINALIZE_TAG = "futureold:finalize_spawn";

    private @Nullable EntitySpawnReason finalizeReason;
    private boolean persistenceRequired;

    protected Mob(final EntityType<?> type, final CompoundTag tag) {
        super(type, tag);
    }

    /** 26.3's: the mob does not despawn (a structure's witch and cat). */
    public void setPersistenceRequired() {
        this.persistenceRequired = true;
    }

    public @Nullable Object finalizeSpawn(
        final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final @Nullable Object groupData
    ) {
        this.finalizeReason = spawnReason;
        return groupData;
    }

    @Override
    public CompoundTag save() {
        CompoundTag out = super.save();
        if (this.persistenceRequired) {
            out.putBoolean("PersistenceRequired", true);
        }
        if (this.finalizeReason != null) {
            out.putString(FINALIZE_TAG, this.finalizeReason.name());
        }
        return out;
    }
}
