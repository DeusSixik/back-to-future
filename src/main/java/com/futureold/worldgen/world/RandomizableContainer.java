package com.futureold.worldgen.world;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.ServerLevelAccessor;
import com.futureold.worldgen.world.level.storage.loot.LootTable;

/** Shim of 26.3's {@code RandomizableContainer}: a container with a loot table (a chest, a barrel, a dispenser). */
public interface RandomizableContainer {

    void setLootTable(@Nullable ResourceKey<LootTable> lootTable, long seed);

    /** 26.3's (a dungeon's chests): the block entity's loot table, with a seed of the random. */
    static void setBlockEntityLootTable(final ServerLevelAccessor level, final RandomSource random, final BlockPos blockEntityPos,
        final ResourceKey<LootTable> lootTable) {
        if (level.getBlockEntity(blockEntityPos) instanceof RandomizableContainer randomizableContainer) {
            randomizableContainer.setLootTable(lootTable, random.nextLong());
        }
    }
}
