package com.futureold.compat;

import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.futureold.block.ModBlocks;
import com.futureold.content.Spec;

import cpw.mods.fml.common.Loader;
import io.github.waterlogging.api.WaterloggingAPI;

/**
 * The Waterlogging mod (modid {@code waterlogging}), a soft dependency: every call to its API is here, and goes
 * through {@link Api} only when the mod is loaded, so that its classes are never touched without it. The mod keeps,
 * draws and spreads the water itself.
 */
public final class Waterlog {

    public static final boolean LOADED = Loader.isModLoaded("waterlogging");

    private Waterlog() {}

    /** Lets the blocks that hold water in 26.3 hold it, at every meta; call in init. */
    public static void register() {
        if (LOADED) {
            Api.register();
        }
    }

    public static boolean isWaterlogged(World world, int x, int y, int z) {
        return LOADED && Api.isWaterlogged(world, x, y, z);
    }

    /** The block there takes water (registered with the mod, not holding any yet). */
    public static boolean canWaterlog(World world, int x, int y, int z) {
        return LOADED && Api.canWaterlog(world, x, y, z);
    }

    public static void setWaterlogged(World world, int x, int y, int z) {
        setWaterlogged(world, x, y, z, true);
    }

    /** Puts water in a block, or takes it out (a sponge). */
    public static void setWaterlogged(World world, int x, int y, int z, boolean water) {
        if (LOADED) {
            Api.setWaterlogged(world, x, y, z, water);
        }
    }

    /** The calls themselves; loaded only with the mod. */
    private static final class Api {

        static void register() {
            for (Map.Entry<Block, Spec.BlockSpec> e : ModBlocks.all()
                .entrySet()) {
                // A double slab is a full block, which holds no water
                if (e.getValue().water && !ModBlocks.isDoubleSlab(e.getKey())) {
                    WaterloggingAPI.registerWaterloggable(e.getKey(), -1);
                }
            }
        }

        static boolean canWaterlog(World world, int x, int y, int z) {
            return !WaterloggingAPI.isWaterlogged(world, x, y, z)
                && WaterloggingAPI.canWaterlog(world, x, y, z, net.minecraftforge.fluids.FluidRegistry.WATER);
        }

        static boolean isWaterlogged(World world, int x, int y, int z) {
            return WaterloggingAPI.isWaterlogged(world, x, y, z);
        }

        static void setWaterlogged(World world, int x, int y, int z, boolean water) {
            WaterloggingAPI.setWaterlogged(world, x, y, z, water);
        }
    }

}
