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
            FillEvents events = new FillEvents();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(events);
            cpw.mods.fml.common.FMLCommonHandler.instance()
                .bus()
                .register(events);
        }
    }

    /**
     * DriedGhastBlock.placeLiquid's sound: a dried ghast standing there that water is about to be put in (the mod's
     * event, which a mere question also sends) is looked at at the end of the tick, and if it holds water now, it
     * soaks. One placed into water has its own sound (setPlacedBy).
     */
    public static final class FillEvents {

        private final java.util.List<Object[]> pending = new java.util.ArrayList<>();

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onWaterloggable(io.github.waterlogging.api.WaterloggableEvent event) {
            World w = event.world;
            if (w == null || w.isRemote || !(event.block instanceof com.futureold.block.BlockDriedGhast)
                || event.fluid != net.minecraftforge.fluids.FluidRegistry.WATER
                || w.getBlock(event.x, event.y, event.z) != event.block
                || event.getResult() == cpw.mods.fml.common.eventhandler.Event.Result.DENY
                || event.getResult() == cpw.mods.fml.common.eventhandler.Event.Result.DEFAULT
                    && !event.isAllowedByDefault()
                || isWaterlogged(w, event.x, event.y, event.z)) {
                return;
            }
            this.pending.add(new Object[] { w, event.x, event.y, event.z });
        }

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onTick(cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent event) {
            if (event.phase != cpw.mods.fml.common.gameevent.TickEvent.Phase.END || this.pending.isEmpty()) {
                return;
            }
            for (Object[] p : this.pending) {
                World w = (World) p[0];
                int x = (Integer) p[1];
                int y = (Integer) p[2];
                int z = (Integer) p[3];
                if (w.getBlock(x, y, z) instanceof com.futureold.block.BlockDriedGhast && isWaterlogged(w, x, y, z)) {
                    com.futureold.block.BlockDriedGhast.onFilled(w, x, y, z);
                }
            }
            this.pending.clear();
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

    /** The block with this meta may hold water (registered with the mod). */
    public static boolean canHold(Block block, int meta) {
        return LOADED && Api.canHold(block, meta);
    }

    /** World generation: water in a block of a chunk not in the world yet (x, z local, y the world's). */
    public static void setWaterlogged(net.minecraft.world.chunk.Chunk chunk, int x, int y, int z) {
        if (LOADED) {
            Api.setWaterlogged(chunk, x, y, z);
        }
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

        static boolean canHold(Block block, int meta) {
            return WaterloggingAPI.canWaterlog(block, meta);
        }

        static void setWaterlogged(net.minecraft.world.chunk.Chunk chunk, int x, int y, int z) {
            WaterloggingAPI.setWaterlogged(chunk, x, y, z, true);
        }

        static boolean isWaterlogged(World world, int x, int y, int z) {
            return WaterloggingAPI.isWaterlogged(world, x, y, z);
        }

        static void setWaterlogged(World world, int x, int y, int z, boolean water) {
            WaterloggingAPI.setWaterlogged(world, x, y, z, water);
        }
    }

}
