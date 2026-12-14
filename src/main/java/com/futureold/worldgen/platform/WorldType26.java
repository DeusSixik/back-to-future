package com.futureold.worldgen.platform;

import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.IChunkProvider;

import io.github.extendedheight.api.ExtendedHeight;
import io.github.extendedheight.api.IBiomeAtProvider;
import io.github.extendedheight.api.IVoidEffectsProvider;
import io.github.extendedheight.api.VoidEffects;

/**
 * The world type with 26.3's generator, as 26.3 names its default preset ("Default"), with the version it is from:
 * "Default (26.3)" (the name is the language files', tools/blocks/generate.py). Its overworld is 26.3's height, −64…319
 * (dimension_type overworld). Made only with ExtendedHeight ({@link #register}); the world creation screen shows it
 * first (mixins/early/client/MixinGuiCreateWorld). Its biomes are 26.3's ({@link LegacyBiome}) at a point
 * ({@link Biomes3D}), what the player sees and the mod reads; to other mods its chunks and its chunk manager
 * ({@link WorldChunkManager26}) give their vanilla pairs ({@link VanillaBiomes}).
 */
public final class WorldType26 extends WorldType implements IVoidEffectsProvider, IBiomeAtProvider {

    /** The level-type (server.properties); generate.py's WORLDGEN_TYPE. */
    public static final String NAME = "default_26_3";
    /** 26.3's overworld: min_y and height of dimension_type/overworld.json. */
    public static final int MIN_Y = -64, MAX_Y = 319;

    public static WorldType26 INSTANCE;

    private WorldType26() {
        super(NAME);
    }

    /** Pre-init, with ExtendedHeight loaded. */
    public static void register() {
        INSTANCE = new WorldType26();
        ExtendedHeight.register(INSTANCE, MIN_Y, MAX_Y);
    }

    /** 26.3's land as 1.7.10's biomes, the same as the chunks' arrays (docs/world-compat.md). */
    @Override
    public WorldChunkManager getChunkManager(World world) {
        return new WorldChunkManager26(world);
    }

    @Override
    public IChunkProvider getChunkGenerator(World world, String options) {
        return new ChunkProvider26(world);
    }

    /**
     * The bottom as 26.3's: the sky and fog darken over the last 32 blocks above the world's bottom and are black under
     * it (26.3's clear colour scale 1/32 from min_y: ExtendedHeight's fog from minY), and the void's particles are only
     * under the bedrock, below min_y (ExtendedHeight puts them below particleBaseY + 8), not in the deepslate.
     */
    private static final VoidEffects VOID = VoidEffects.of(true, MIN_Y - 8, 0.5F);

    @Override
    public VoidEffects getVoidEffects(World world) {
        return VOID;
    }

    /** 26.3's biome at a point: its quart's, as the chunk keeps them (null until known: the column's vanilla one). */
    @Override
    public BiomeGenBase getBiome(World world, int x, int y, int z, BiomeGenBase columnBiome) {
        return Biomes3D.at(world, x, y, z);
    }

    /** 26.3's overworld: attribute visual/cloud_height of dimension_type/overworld.json. */
    @Override
    public float getCloudHeight() {
        return 192.33F;
    }
}
