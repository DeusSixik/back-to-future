// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.AppendLoot (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.storage.loot.LootTable;
import com.futureold.worldgen.annotations.Nullable;

public class AppendLoot implements RuleBlockEntityModifier {
   public static final MapCodec<AppendLoot> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(LootTable.KEY_CODEC.fieldOf("loot_table").forGetter(c -> c.lootTable)).apply(i, AppendLoot::new)
   );
   private final ResourceKey<LootTable> lootTable;

   public AppendLoot(final ResourceKey<LootTable> lootTable) {
      this.lootTable = lootTable;
   }

   @Override
   public CompoundTag apply(final RandomSource random, final @Nullable CompoundTag existingTag) {
      CompoundTag result = existingTag == null ? new CompoundTag() : existingTag.copy();
      result.store("LootTable", LootTable.KEY_CODEC, this.lootTable);
      result.putLong("LootTableSeed", random.nextLong());
      return result;
   }

   @Override
   public RuleBlockEntityModifierType<?> getType() {
      return RuleBlockEntityModifierType.APPEND_LOOT;
   }
}
