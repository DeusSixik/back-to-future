package com.futureold.worldgen.world.level.levelgen;

import com.futureold.worldgen.util.Interval;
import com.futureold.worldgen.util.context.ContextKey;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySampler;

/**
 * Shim of 26.3's {@code Beardifier} (the ground structures raise or carve around them) until structures are ported:
 * its keys only; with no beardifier in the context its density is 26.3's default, 0.
 */
public abstract class Beardifier implements DensitySampler {

    public static final Interval RANGE = Interval.INFINITE;
    public static final ContextKey<Beardifier> CONTEXT_KEY = ContextKey.vanilla("beardifier");

}
