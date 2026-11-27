// Ported from Minecraft 26.3: net.minecraft.core.TypedInstance (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.core;

import java.util.stream.Stream;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.tags.TagKey;

public interface TypedInstance<T> {
   Holder<T> typeHolder();

   default Stream<TagKey<T>> tags() {
      return this.typeHolder().tags();
   }

   default boolean is(final TagKey<T> tag) {
      return this.typeHolder().is(tag);
   }

   default boolean is(final HolderSet<T> set) {
      return set.contains(this.typeHolder());
   }

   default boolean is(final T rawType) {
      return this.typeHolder().value() == rawType;
   }

   default boolean is(final Holder<T> type) {
      return this.typeHolder() == type;
   }

   default boolean is(final ResourceKey<T> type) {
      return this.typeHolder().is(type);
   }
}
