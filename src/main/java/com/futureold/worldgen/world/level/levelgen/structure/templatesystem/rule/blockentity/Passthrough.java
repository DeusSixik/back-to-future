// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.Passthrough (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.annotations.Nullable;

public class Passthrough implements RuleBlockEntityModifier {
   public static final Passthrough INSTANCE = new Passthrough();
   public static final MapCodec<Passthrough> CODEC = MapCodec.unit(INSTANCE);

   @Override
   public @Nullable CompoundTag apply(final RandomSource random, final @Nullable CompoundTag existingTag) {
      return existingTag;
   }

   @Override
   public RuleBlockEntityModifierType<?> getType() {
      return RuleBlockEntityModifierType.PASSTHROUGH;
   }
}
