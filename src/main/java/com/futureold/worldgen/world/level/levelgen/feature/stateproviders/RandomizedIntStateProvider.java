// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.block.state.properties.Property;
import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.logging.Logger;

public class RandomizedIntStateProvider implements BlockStateProvider {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<RandomizedIntStateProvider> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("source").forGetter(c -> c.source),
            Codec.STRING.fieldOf("property").forGetter(c -> c.propertyName),
            IntProviders.CODEC.fieldOf("values").forGetter(c -> c.values)
         )
         .apply(i, RandomizedIntStateProvider::new)
   );
   private final Holder<BlockStateProvider> source;
   private final String propertyName;
   private @Nullable IntegerProperty property;
   private final IntProvider values;

   public RandomizedIntStateProvider(final BlockStateProvider source, final IntegerProperty property, final IntProvider values) {
      this.source = Holder.direct(source);
      this.property = property;
      this.propertyName = property.getName();
      this.values = values;
      Collection<Integer> possibleValues = property.getPossibleValues();

      for (int i = values.minInclusive(); i <= values.maxInclusive(); i++) {
         if (!possibleValues.contains(i)) {
            throw new IllegalArgumentException("Property value out of range: " + property.getName() + ": " + i);
         }
      }
   }

   public RandomizedIntStateProvider(final Holder<BlockStateProvider> source, final String propertyName, final IntProvider values) {
      this.source = source;
      this.propertyName = propertyName;
      this.values = values;
   }

   @Override
   public MapCodec<RandomizedIntStateProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      BlockState unmodifiedState = this.source.value().getState(level, random, pos);
      if (this.property == null || !unmodifiedState.hasProperty(this.property)) {
         IntegerProperty property = findProperty(unmodifiedState, this.propertyName);
         if (property == null) {
            return unmodifiedState;
         }

         for (int i = this.values.minInclusive(); i <= this.values.maxInclusive(); i++) {
            if (property.getInternalIndex(i) == -1) {
               LOGGER.error(
                  "Tried to randomize int for property {} that does not support value {} in randomized range {}",
                  new Object[]{this.propertyName, i, this.values}
               );
               return unmodifiedState;
            }
         }

         this.property = property;
      }

      return unmodifiedState.setValue(this.property, this.values.sample(random));
   }

   private static @Nullable IntegerProperty findProperty(final BlockState source, final String propertyName) {
      Collection<Property<?>> properties = source.getProperties();
      Optional<IntegerProperty> found = properties.stream()
         .filter(p -> p.getName().equals(propertyName))
         .filter(p -> p instanceof IntegerProperty)
         .map(p -> (IntegerProperty)p)
         .findAny();
      return found.orElse(null);
   }
}
