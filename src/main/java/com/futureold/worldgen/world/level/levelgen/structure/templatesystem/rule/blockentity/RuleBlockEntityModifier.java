// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.annotations.Nullable;

public interface RuleBlockEntityModifier {
   Codec<RuleBlockEntityModifier> CODEC = BuiltInRegistries.RULE_BLOCK_ENTITY_MODIFIER
      .byNameCodec()
      .dispatch(RuleBlockEntityModifier::getType, RuleBlockEntityModifierType::codec);

   @Nullable CompoundTag apply(final RandomSource random, final @Nullable CompoundTag existingTag);

   RuleBlockEntityModifierType<?> getType();
}
