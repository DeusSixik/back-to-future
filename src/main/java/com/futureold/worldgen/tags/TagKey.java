// Ported from Minecraft 26.4: net.minecraft.tags.TagKey (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.tags;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import java.util.Optional;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;

public record TagKey<T>(ResourceKey<? extends Registry<T>> registry, Identifier location) {
   private static final Interner<TagKey<?>> VALUES = Interners.newWeakInterner();

   @Deprecated
   public TagKey {
   }

   public static <T> Codec<TagKey<T>> codec(final ResourceKey<? extends Registry<T>> registryName) {
      return Identifier.CODEC.xmap(name -> create(registryName, name), TagKey::location);
   }

   public static <T> Codec<TagKey<T>> hashedCodec(final ResourceKey<? extends Registry<T>> registryName) {
      return Codec.STRING
         .comapFlatMap(
            name -> name.startsWith("#") ? Identifier.read(name.substring(1)).map(id -> create(registryName, id)) : DataResult.error(() -> "Not a tag id"),
            e -> "#" + e.location
         );
   }

   public static <T> TagKey<T> create(final ResourceKey<? extends Registry<? extends T>> registry, final Identifier location) {
      ResourceKey<? extends Registry<T>> castAway = (ResourceKey<? extends Registry<T>>)registry;
      return (TagKey<T>)VALUES.intern(new TagKey<>(castAway, location));
   }

   public boolean isFor(final ResourceKey<? extends Registry<?>> registry) {
      return this.registry == registry;
   }

   public <E> Optional<TagKey<E>> cast(final ResourceKey<? extends Registry<E>> registry) {
      return this.isFor(registry) ? Optional.of((TagKey<E>)this) : Optional.empty();
   }

   @Override
   public String toString() {
      return "TagKey[" + this.registry.identifier() + " / " + this.location + "]";
   }
}
