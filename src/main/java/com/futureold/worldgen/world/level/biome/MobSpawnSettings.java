package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.entity.EntityType;

/**
 * Shim of 26.3's {@code MobSpawnSettings}: its spawner data, as a structure's spawn overrides name them (a biome's mobs
 * are read by platform/LegacyBiome). The mob is its 26.3 id.
 */
public final class MobSpawnSettings {

    private MobSpawnSettings() {}

    /** 26.3's (the count an IntProvider: a number or a provider). */
    public record SpawnerData(EntityType<?> type, IntProvider count) {

        private static final Codec<EntityType<?>> ENTITY_TYPE = Codec.STRING.xmap(EntityType::of, EntityType::id);
        public static final MapCodec<MobSpawnSettings.SpawnerData> CODEC = RecordCodecBuilder.<MobSpawnSettings.SpawnerData>mapCodec(
            i -> i.group(
                    ENTITY_TYPE.fieldOf("type").forGetter(MobSpawnSettings.SpawnerData::type),
                    IntProviders.CODEC.fieldOf("count").forGetter(MobSpawnSettings.SpawnerData::count)
                )
                .apply(i, MobSpawnSettings.SpawnerData::new)
        );
    }
}
