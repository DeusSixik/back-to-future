// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.material.rule.RuleEvaluator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.rule;

import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.annotations.Nullable;

@FunctionalInterface
public interface RuleEvaluator {
   @Nullable BlockState tryApply(int blockX, int blockY, int blockZ);
}
