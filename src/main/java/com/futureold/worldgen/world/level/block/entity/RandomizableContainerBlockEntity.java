package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.storage.loot.LootTable;

/** Shim of 26.3's {@code RandomizableContainerBlockEntity}: a container whose loot table is rolled with its seed. */
public class RandomizableContainerBlockEntity extends BlockEntity {

    protected @Nullable ResourceKey<LootTable> lootTable;
    protected long lootTableSeed;

    public RandomizableContainerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }

    /** 26.3's RandomizableContainer.setLootTable. */
    public void setLootTable(final @Nullable ResourceKey<LootTable> lootTable, final long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
    }

    public @Nullable ResourceKey<LootTable> getLootTable() {
        return this.lootTable;
    }

    public long getLootTableSeed() {
        return this.lootTableSeed;
    }
}
