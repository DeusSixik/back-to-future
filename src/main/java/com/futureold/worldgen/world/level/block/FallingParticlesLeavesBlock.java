// Ported from Minecraft 26.4: net.minecraft.world.level.block.FallingParticlesLeavesBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public abstract class FallingParticlesLeavesBlock extends LeavesBlock {
   protected final float leafParticleChance;

   public FallingParticlesLeavesBlock(final float leafParticleChance, final BlockBehaviour.Properties properties) {
      super(properties);
      this.leafParticleChance = leafParticleChance;
   }
}
