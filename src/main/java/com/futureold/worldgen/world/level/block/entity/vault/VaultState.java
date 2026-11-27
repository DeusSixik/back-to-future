package com.futureold.worldgen.world.level.block.entity.vault;

import com.futureold.worldgen.util.StringRepresentable;

/** Shim of 26.3's {@code VaultState}: the block state's values and their light (the vault's logic is the mod's). */
public enum VaultState implements StringRepresentable {
    INACTIVE("inactive", 6),
    ACTIVE("active", 12),
    UNLOCKING("unlocking", 12),
    EJECTING("ejecting", 12);

    private final String stateName;
    private final int lightLevel;

    VaultState(final String stateName, final int lightLevel) {
        this.stateName = stateName;
        this.lightLevel = lightLevel;
    }

    @Override
    public String getSerializedName() {
        return this.stateName;
    }

    public int lightLevel() {
        return this.lightLevel;
    }
}
