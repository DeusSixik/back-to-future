// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

@FunctionalInterface
public interface ConditionEvaluator {
   boolean test();
}
