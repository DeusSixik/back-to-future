package com.futureold.worldgen.core;

import java.util.function.Function;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;

/** Shim of 26.4's {@code WritableRegistry}: the registry a bootstrap method fills ({@link Registry#register}). */
public class WritableRegistry<T> extends Registry<T> {

    public WritableRegistry(ResourceKey<? extends Registry<T>> key, @Nullable Function<Identifier, T> loader) {
        super(key, loader);
    }
}
