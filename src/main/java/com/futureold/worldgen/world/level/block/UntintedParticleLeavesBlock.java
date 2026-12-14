// Ported from Minecraft 26.4: net.minecraft.world.level.block.UntintedParticleLeavesBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class UntintedParticleLeavesBlock extends FallingParticlesLeavesBlock {

   public UntintedParticleLeavesBlock(final float leafParticleChance, final BlockBehaviour.Properties properties) {
      super(leafParticleChance, properties);
   }
}
