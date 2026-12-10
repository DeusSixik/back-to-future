package com.futureold.worldgen.world.entity.vehicle.minecart;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.entity.Entity;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.level.ServerLevelAccessor;
import com.futureold.worldgen.world.level.storage.loot.LootTable;

/**
 * Shim of 26.3's {@code MinecartChest} in generation: a mineshaft's chest minecart, its place and loot table (and the
 * table's seed). The proto chunk keeps its saved tag (26.3's: {@code LootTable}, {@code LootTableSeed}); the game makes
 * 1.7.10's chest minecart of it and rolls the table into it (platform/Entities26). Members are 26.3's.
 */
public class MinecartChest extends Entity {

    private @Nullable ResourceKey<LootTable> lootTable;
    private long lootTableSeed;

    public MinecartChest(final EntityType<? extends MinecartChest> type, final ServerLevelAccessor.Level level) {
        super(type, new CompoundTag());
    }

    /** 26.3's AbstractMinecart.setInitialPos. */
    public void setInitialPos(final double x, final double y, final double z) {
        this.setPos(x, y, z);
    }

    /** 26.3's AbstractMinecartContainer.setLootTable. */
    public void setLootTable(final ResourceKey<LootTable> lootTable, final long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
    }

    public @Nullable ResourceKey<LootTable> getContainerLootTable() {
        return this.lootTable;
    }

    public long getContainerLootTableSeed() {
        return this.lootTableSeed;
    }

    /** With 26.3's ContainerEntity.addChestVehicleSaveData: the table and its seed (an empty container saves no items). */
    @Override
    public CompoundTag save() {
        CompoundTag out = super.save();
        if (this.lootTable != null) {
            out.putString("LootTable", this.lootTable.identifier().toString());
            if (this.lootTableSeed != 0L) {
                out.putLong("LootTableSeed", this.lootTableSeed);
            }
        }
        return out;
    }
}
