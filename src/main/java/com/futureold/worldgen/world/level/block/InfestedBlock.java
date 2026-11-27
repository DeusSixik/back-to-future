// Ported from Minecraft 26.3: net.minecraft.world.level.block.InfestedBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Supplier;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.Property;

public class InfestedBlock extends Block {
   private final Block hostBlock;
   private static final Map<Block, Block> BLOCK_BY_HOST_BLOCK = Maps.newIdentityHashMap();
   private static final Map<BlockState, BlockState> HOST_TO_INFESTED_STATES = Maps.newIdentityHashMap();
   private static final Map<BlockState, BlockState> INFESTED_TO_HOST_STATES = Maps.newIdentityHashMap();

   public InfestedBlock(final Block hostBlock, final BlockBehaviour.Properties properties) {
      super(properties.destroyTime(hostBlock.defaultDestroyTime() / 2.0F).explosionResistance(0.75F));
      this.hostBlock = hostBlock;
      BLOCK_BY_HOST_BLOCK.put(hostBlock, this);
   }

   public Block getHostBlock() {
      return this.hostBlock;
   }

   public static boolean isCompatibleHostBlock(final BlockState blockState) {
      return BLOCK_BY_HOST_BLOCK.containsKey(blockState.getBlock());
   }

   public static BlockState infestedStateByHost(final BlockState hostState) {
      return getNewStateWithProperties(HOST_TO_INFESTED_STATES, hostState, () -> BLOCK_BY_HOST_BLOCK.get(hostState.getBlock()).defaultBlockState());
   }

   public BlockState hostStateByInfested(final BlockState infestedState) {
      return getNewStateWithProperties(INFESTED_TO_HOST_STATES, infestedState, () -> this.getHostBlock().defaultBlockState());
   }

   private static BlockState getNewStateWithProperties(
      final Map<BlockState, BlockState> map, final BlockState oldState, final Supplier<BlockState> newStateSupplier
   ) {
      return map.computeIfAbsent(oldState, k -> {
         BlockState newState = newStateSupplier.get();

         for (Property<?> property : k.getProperties()) {
            newState = BlockBehaviour.BlockStateBase.copyProperty(k, newState, property);
         }

         return newState;
      });
   }
}
