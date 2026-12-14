// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.AppendStatic (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.annotations.Nullable;

public class AppendStatic implements RuleBlockEntityModifier {
   public static final MapCodec<AppendStatic> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(CompoundTag.CODEC.fieldOf("data").forGetter(r -> r.tag)).apply(i, AppendStatic::new)
   );
   private final CompoundTag tag;

   public AppendStatic(final CompoundTag tag) {
      this.tag = tag;
   }

   @Override
   public CompoundTag apply(final RandomSource random, final @Nullable CompoundTag existingTag) {
      return existingTag == null ? this.tag.copy() : existingTag.merge(this.tag);
   }

   @Override
   public RuleBlockEntityModifierType<?> getType() {
      return RuleBlockEntityModifierType.APPEND_STATIC;
   }
}
