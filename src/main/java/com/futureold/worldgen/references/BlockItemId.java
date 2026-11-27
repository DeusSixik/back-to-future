package com.futureold.worldgen.references;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.block.Block;

/** Shim of 26.3's {@code BlockItemId}: the block's key (its item is the game's). */
public record BlockItemId(ResourceKey<Block> block) {

    public static BlockItemId create(final Identifier blockId, final Identifier itemId) {
        return new BlockItemId(ResourceKey.create(Registries.BLOCK, blockId));
    }

    public static BlockItemId create(final String blockName, final String itemName) {
        return create(Identifier.withDefaultNamespace(blockName), Identifier.withDefaultNamespace(itemName));
    }

    public static BlockItemId create(final String name) {
        Identifier id = Identifier.withDefaultNamespace(name);
        return create(id, id);
    }
}
