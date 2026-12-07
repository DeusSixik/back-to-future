package com.futureold.worldgen.world.level.storage.loot;

/**
 * Shim of 26.3's {@code LootTable}: generation names a table by its key only (a chest's); the game rolls it
 * (block/TrialSpawners.roll over the generator's tables, platform/BlockEntities26).
 */
public final class LootTable {

    private LootTable() {}
}
