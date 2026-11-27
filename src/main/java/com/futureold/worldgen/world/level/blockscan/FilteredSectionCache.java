// Ported from Minecraft 26.3: net.minecraft.world.level.blockscan.FilteredSectionCache (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.blockscan;

import java.util.function.Predicate;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.SectionPos;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkAccess;
import com.futureold.worldgen.world.level.chunk.LevelChunkSection;
import com.futureold.worldgen.annotations.Nullable;

public class FilteredSectionCache {
   private final LevelReader level;
   private final FilteredSectionCache.@Nullable CacheEntry[] sectionCache;
   private final Predicate<BlockState> statePredicate;

   public FilteredSectionCache(final LevelReader level, final Predicate<BlockState> statePredicate) {
      this.level = level;
      this.statePredicate = statePredicate;
      this.sectionCache = new FilteredSectionCache.CacheEntry[8];
   }

   public @Nullable BlockState getBlockState(final BlockPos pos) {
      int sectionX = SectionPos.blockToSectionCoord(pos.getX());
      int sectionY = SectionPos.blockToSectionCoord(pos.getY());
      int sectionZ = SectionPos.blockToSectionCoord(pos.getZ());
      if (sectionY >= this.level.getMinSectionY() && sectionY <= this.level.getMaxSectionY()) {
         LevelChunkSection section = this.getOrLoad(sectionX, sectionY, sectionZ);
         if (section == null) {
            return null;
         }

         int relativeX = SectionPos.sectionRelative(pos.getX());
         int relativeY = SectionPos.sectionRelative(pos.getY());
         int relativeZ = SectionPos.sectionRelative(pos.getZ());
         BlockState blockState = section.getBlockState(relativeX, relativeY, relativeZ);
         return this.statePredicate.test(blockState) ? blockState : null;
      } else {
         BlockState air = Blocks.AIR.defaultBlockState();
         return this.statePredicate.test(air) ? air : null;
      }
   }

   private @Nullable LevelChunkSection getOrLoad(final int sectionX, final int sectionY, final int sectionZ) {
      int hash = this.getHash(sectionX, sectionY, sectionZ);
      FilteredSectionCache.CacheEntry cacheEntry = this.sectionCache[hash];
      if (cacheEntry == null || cacheEntry.sectionX != sectionX || cacheEntry.sectionY != sectionY || cacheEntry.sectionZ != sectionZ) {
         ChunkAccess chunk = this.level.getChunk(sectionX, sectionZ);
         LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY));
         cacheEntry = new FilteredSectionCache.CacheEntry(section.maybeHas(this.statePredicate) ? section : null, sectionX, sectionY, sectionZ);
         this.sectionCache[hash] = cacheEntry;
      }

      return cacheEntry.chunkSection;
   }

   private int getHash(final int sectionX, final int sectionY, final int sectionZ) {
      int relativeX = sectionX & 1;
      int relativeY = sectionY & 1;
      int relativeZ = sectionZ & 1;
      return ((relativeZ << 1) + relativeY << 1) + relativeX;
   }

   private record CacheEntry(@Nullable LevelChunkSection chunkSection, int sectionX, int sectionY, int sectionZ) {
   }
}
