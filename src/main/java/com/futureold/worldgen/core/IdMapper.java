// Ported from Minecraft 26.3: net.minecraft.core.IdMapper (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.core;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.futureold.worldgen.fastutil.objects.Reference2IntMap;
import com.futureold.worldgen.fastutil.objects.Reference2IntOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import com.futureold.worldgen.annotations.Nullable;

public class IdMapper<T> implements IdMap<T> {
   private int nextId;
   private final Reference2IntMap<T> tToId;
   private final List<T> idToT;

   public IdMapper() {
      this(512);
   }

   public IdMapper(final int expectedSize) {
      this.idToT = Lists.newArrayListWithExpectedSize(expectedSize);
      this.tToId = new Reference2IntOpenHashMap(expectedSize);
      this.tToId.defaultReturnValue(-1);
   }

   public void addMapping(final T thing, final int id) {
      this.tToId.put(thing, id);

      while (this.idToT.size() <= id) {
         this.idToT.add(null);
      }

      this.idToT.set(id, thing);
      if (this.nextId <= id) {
         this.nextId = id + 1;
      }
   }

   public void add(final T thing) {
      this.addMapping(thing, this.nextId);
   }

   @Override
   public int getId(final T thing) {
      return this.tToId.getInt(thing);
   }

   @Override
   public final @Nullable T byId(final int id) {
      return id >= 0 && id < this.idToT.size() ? this.idToT.get(id) : null;
   }

   @Override
   public Iterator<T> iterator() {
      return Iterators.filter(this.idToT.iterator(), Objects::nonNull);
   }

   public boolean contains(final int id) {
      return this.byId(id) != null;
   }

   @Override
   public int size() {
      return this.tToId.size();
   }
}
