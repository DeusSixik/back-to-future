package com.futureold.worldgen.world.level.block.entity;

import java.util.Optional;

import com.futureold.worldgen.annotations.Nullable;

/**
 * Shim of 26.3's {@code BlockEntityType} at generation: a kind of the block entity shims, what
 * {@code getBlockEntity(pos, type)} looks for (the desert pyramid's suspicious sand).
 */
public final class BlockEntityType<T extends BlockEntity> {

    private final Class<T> type;

    BlockEntityType(final Class<T> type) {
        this.type = type;
    }

    /** 26.3's BlockGetter.getBlockEntity(pos, type): the entity if it is of the kind. */
    public Optional<T> of(final @Nullable BlockEntity blockEntity) {
        return this.type.isInstance(blockEntity) ? Optional.of(this.type.cast(blockEntity)) : Optional.empty();
    }
}
