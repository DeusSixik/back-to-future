// Ported from Minecraft 26.3: net.minecraft.world.level.block.TintedParticleLeavesBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class TintedParticleLeavesBlock extends FallingParticlesLeavesBlock {
   public TintedParticleLeavesBlock(final float leafParticleChance, final BlockBehaviour.Properties properties) {
      super(leafParticleChance, properties);
   }
}
