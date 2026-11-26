package com.futureold.worldgen.core;

import java.util.Optional;

import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.tags.TagKey;

/** Shim of 26.3's {@code HolderGetter}: entries of a registry by key, and its tags. */
public interface HolderGetter<T> {

    Optional<Holder.Reference<T>> get(ResourceKey<T> key);

    default Holder.Reference<T> getOrThrow(ResourceKey<T> key) {
        return get(key).orElseThrow(() -> new IllegalStateException("Missing element " + key));
    }

    Optional<HolderSet.Named<T>> get(TagKey<T> tag);

    default HolderSet.Named<T> getOrThrow(TagKey<T> tag) {
        return get(tag).orElseThrow(() -> new IllegalStateException("Missing tag " + tag));
    }
}
