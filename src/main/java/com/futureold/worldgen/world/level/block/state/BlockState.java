// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.BlockState (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.properties.Property;

public class BlockState extends BlockBehaviour.BlockStateBase {
   public static final Codec<BlockState> FULL_CODEC = codec(BuiltInRegistries.BLOCK.byNameCodec(), Block::defaultBlockState, Block::getStateDefinition)
      .stable();
   private static final Codec<Either<Block, BlockState>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(BuiltInRegistries.BLOCK.byNameCodec(), FULL_CODEC);
   public static final Codec<BlockState> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(
      either -> (BlockState)either.map(Block::defaultBlockState, f -> f),
      state -> state == state.getBlock().defaultBlockState() ? Either.left(state.getBlock()) : Either.right(state)
   );

   public BlockState(final Block owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
      super(owner, propertyKeys, propertyValues);
   }

   @Override
   protected BlockState asState() {
      return this;
   }
}
