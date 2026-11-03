package com.futureold.compat;

import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;
import io.github.extendedheight.api.ExtendedHeight;

/**
 * The world's build limits, as 26.3's {@code level.getMinY()} / {@code getMaxY()}. The ExtendedHeight mod (modid
 * {@code extendedheight}, a soft dependency) can put a world's bottom below 0 and its top above 255; its API is
 * called here only, and only when the mod is loaded. The top needs no API: the mod makes {@link World#getHeight()}
 * the world's {@code maxY + 1}.
 */
public final class Height {

    public static final boolean LOADED = Loader.isModLoaded("extendedheight");

    private Height() {}

    /** The lowest y a block can be at: 0 in a vanilla world. */
    public static int minY(World world) {
        return LOADED ? Api.minY(world) : 0;
    }

    /** The highest y a block can be at: 255 in a vanilla world. */
    public static int maxY(World world) {
        return world.getHeight() - 1;
    }

    /** 26.3's {@code isOutsideBuildHeight}. */
    public static boolean isOutside(World world, int y) {
        return y < minY(world) || y > maxY(world);
    }

    /** The calls themselves; loaded only with the mod. */
    private static final class Api {

        static int minY(World world) {
            return ExtendedHeight.getMinY(world);
        }
    }
}
