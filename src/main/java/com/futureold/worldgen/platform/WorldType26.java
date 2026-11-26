package com.futureold.worldgen.platform;

import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;

import io.github.extendedheight.api.ExtendedHeight;

/**
 * The world type with 26.3's generator, as 26.3 names its default preset ("Default"), with the version it is from:
 * "Default (26.3)" (the name is the language files', tools/blocks/generate.py). Its overworld is 26.3's height, −64…319
 * (dimension_type overworld). Made only with ExtendedHeight ({@link #register}); the world creation screen shows it
 * first (mixins/early/client/MixinGuiCreateWorld).
 */
public final class WorldType26 extends WorldType {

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

    @Override
    public IChunkProvider getChunkGenerator(World world, String options) {
        return new ChunkProvider26(world);
    }

    /** 26.3's overworld: attribute visual/cloud_height of dimension_type/overworld.json. */
    @Override
    public float getCloudHeight() {
        return 192.33F;
    }
}
