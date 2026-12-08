package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.storage.loot.LootTable;

/** Shim of 26.3's {@code RandomizableContainerBlockEntity}: a container whose loot table is rolled with its seed. */
public class RandomizableContainerBlockEntity extends BlockEntity implements com.futureold.worldgen.world.RandomizableContainer {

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

    /** 26.3's RandomizableContainer.tryLoadLootTable: a template's chest names its table (and its seed). */
    @Override
    protected void loadAdditional(final com.futureold.worldgen.nbt.CompoundTag tag) {
        tag.read("LootTable", LootTable.KEY_CODEC).ifPresent(key -> {
            this.lootTable = key;
            this.lootTableSeed = tag.getLongOr("LootTableSeed", 0L);
        });
    }

    public @Nullable ResourceKey<LootTable> getLootTable() {
        return this.lootTable;
    }

    public long getLootTableSeed() {
        return this.lootTableSeed;
    }
}
