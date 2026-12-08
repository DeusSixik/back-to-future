package com.futureold.worldgen.world;

/** Shim of 26.3's {@code DifficultyInstance}: the local difficulty; the game's mob reads its own when it is placed. */
public final class DifficultyInstance {

    public static final DifficultyInstance NONE = new DifficultyInstance();

    private DifficultyInstance() {}
}
