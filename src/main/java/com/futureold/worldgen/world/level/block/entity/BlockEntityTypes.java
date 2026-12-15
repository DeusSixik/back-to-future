package com.futureold.worldgen.world.level.block.entity;

/** Shim of 26.3's {@code BlockEntityTypes}: the kinds generation looks for (a line per kind). */
public final class BlockEntityTypes {

    public static final BlockEntityType<BrushableBlockEntity> BRUSHABLE_BLOCK = new BlockEntityType<>(BrushableBlockEntity.class);
    public static final BlockEntityType<BeehiveBlockEntity> BEEHIVE = new BlockEntityType<>(BeehiveBlockEntity.class);

    private BlockEntityTypes() {}
}
