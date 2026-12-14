// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.annotations.Nullable;

public class BlockRotProcessor implements StructureProcessor {
   public static final MapCodec<BlockRotProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).optionalFieldOf("rottable_blocks").forGetter(t -> t.rottableBlocks),
            Codec.floatRange(0.0F, 1.0F).fieldOf("integrity").forGetter(t -> t.integrity)
         )
         .apply(i, BlockRotProcessor::new)
   );
   private final Optional<HolderSet<Block>> rottableBlocks;
   private final float integrity;

   public BlockRotProcessor(final HolderSet<Block> tag, final float integrity) {
      this(Optional.of(tag), integrity);
   }

   public BlockRotProcessor(final float integrity) {
      this(Optional.empty(), integrity);
   }

   private BlockRotProcessor(final Optional<HolderSet<Block>> blockTagKey, final float integrity) {
      this.integrity = integrity;
      this.rottableBlocks = blockTagKey;
   }

   @Override
   public StructureTemplate.@Nullable StructureBlockInfo processBlock(
      final LevelReader level,
      final BlockPos targetPosition,
      final BlockPos referencePos,
      final BlockPos templateRelativePos,
      final StructureTemplate.StructureBlockInfo processedBlockInfo,
      final StructurePlaceSettings settings
   ) {
      RandomSource random = settings.getRandom(processedBlockInfo.pos());
      return (!this.rottableBlocks.isPresent() || processedBlockInfo.state().is(this.rottableBlocks.get())) && !(random.nextFloat() <= this.integrity)
         ? null
         : processedBlockInfo;
   }

   @Override
   public MapCodec<BlockRotProcessor> codec() {
      return MAP_CODEC;
   }
}
