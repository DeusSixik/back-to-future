package com.futureold.worldgen.resources;

import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderGetter;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.platform.WorldgenRegistries;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;

/** Shim of 26.3's {@code RegistryOps}: what a codec takes from the registries it reads with ({@link WorldgenRegistries}). */
public final class RegistryOps {

    private RegistryOps() {}

    public static <E, O> RecordCodecBuilder<O, HolderGetter<E>> retrieveGetter(final ResourceKey<? extends Registry<? extends E>> registryKey) {
        return RecordCodecBuilder.fromDecoder(MapCodec.unit(() -> (HolderGetter<E>) (Object) WorldgenRegistries.registry((ResourceKey) registryKey)));
    }

    public static <E, O> RecordCodecBuilder<O, Holder.Reference<E>> retrieveElement(final ResourceKey<E> key) {
        return RecordCodecBuilder.fromDecoder(MapCodec.unit(() -> {
            Registry<E> registry = WorldgenRegistries.registry(ResourceKey.createRegistryKey(key.registry()));
            return registry.getOrThrow(key);
        }));
    }
}
