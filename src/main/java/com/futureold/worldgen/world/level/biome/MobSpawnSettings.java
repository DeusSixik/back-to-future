package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.world.entity.EntityType;

/**
 * Shim of 26.3's {@code MobSpawnSettings}: its spawner data, as a structure's spawn overrides name them (a biome's mobs
 * are read by platform/LegacyBiome). The mob is its 26.3 id.
 */
public final class MobSpawnSettings {

    private MobSpawnSettings() {}

    public record SpawnerData(EntityType<?> type, int minCount, int maxCount) {

        private static final Codec<EntityType<?>> ENTITY_TYPE = Codec.STRING.xmap(EntityType::of, EntityType::id);
        public static final MapCodec<MobSpawnSettings.SpawnerData> CODEC = RecordCodecBuilder.<MobSpawnSettings.SpawnerData>mapCodec(
            i -> i.group(
                    ENTITY_TYPE.fieldOf("type").forGetter(d -> d.type),
                    ExtraCodecs.POSITIVE_INT.fieldOf("minCount").forGetter(e -> e.minCount),
                    ExtraCodecs.POSITIVE_INT.fieldOf("maxCount").forGetter(e -> e.maxCount)
                )
                .apply(i, MobSpawnSettings.SpawnerData::new)
        );
    }
}
