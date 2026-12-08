package com.futureold.worldgen.world.level.storage;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.util.ProblemReporter;

/**
 * Shim of 26.3's {@code TagValueInput}: the saved data a block entity or a mob is loaded from. Here only its tag: the
 * data goes to the game as it is (platform/BlockEntities26, Entities26).
 */
public final class TagValueInput {

    private final CompoundTag tag;

    private TagValueInput(final CompoundTag tag) {
        this.tag = tag;
    }

    public static TagValueInput create(final ProblemReporter problemReporter, final CompoundTag tag) {
        return new TagValueInput(tag);
    }

    public CompoundTag tag() {
        return this.tag;
    }
}
