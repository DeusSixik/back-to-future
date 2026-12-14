// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.Clear (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.annotations.Nullable;

public class Clear implements RuleBlockEntityModifier {
   private static final Clear INSTANCE = new Clear();
   public static final MapCodec<Clear> CODEC = MapCodec.unit(INSTANCE);

   @Override
   public CompoundTag apply(final RandomSource random, final @Nullable CompoundTag existingTag) {
      return new CompoundTag();
   }

   @Override
   public RuleBlockEntityModifierType<?> getType() {
      return RuleBlockEntityModifierType.CLEAR;
   }
}
