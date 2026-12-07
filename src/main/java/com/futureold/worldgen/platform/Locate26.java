package com.futureold.worldgen.platform;

import java.util.Set;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.datafixers.util.Pair;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkAccess;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.material.FluidState;

/**
 * /locate in a world "Default (26.3)" (command/LocateCommand): its biomes are 26.3's biome source's (its 1.7.10 columns
 * and points are the same, LegacyBiome and Biomes3D), found as ServerLevel.findClosestBiome3d (BiomeSource.findClosestBiome3d over the level's height). Only
 * with ExtendedHeight (the generator's classes need it).
 */
public final class Locate26 {

    private Locate26() {}

    /** The generator of 26.3 of the world, or null (another world type, or the client). */
    public static Terrain26 terrain(World world) {
        if (WorldType26.INSTANCE == null || world.getWorldInfo().getTerrainType() != WorldType26.INSTANCE
            || !(world instanceof WorldServer)
            || !(((WorldServer) world).theChunkProviderServer.currentChunkProvider instanceof ChunkProvider26)) {
            return null;
        }
        return ((ChunkProvider26) ((WorldServer) world).theChunkProviderServer.currentChunkProvider).decorations().terrain();
    }

    /** Whether the world's generator is 26.3's. */
    public static boolean is26(World world) {
        return terrain(world) != null;
    }

    /**
     * ServerLevel.findClosestBiome3d: the nearest biome of these names (26.3's, without the namespace): {x, y, z, its
     * registered name}, or null.
     */
    public static Object[] findClosestBiome3d(World world, Set<String> names, int x, int y, int z, int radius,
        int horizontalStep, int verticalStep) {
        Terrain26 terrain = terrain(world);
        if (terrain == null) {
            return null;
        }
        Pair<BlockPos, Holder<Biome>> found = terrain.biomeSource().findClosestBiome3d(
            new BlockPos(x, y, z), radius, horizontalStep, verticalStep,
            b -> names.contains(strip(b.getRegisteredName())), terrain.randomState(), new Height(terrain));
        if (found == null) {
            return null;
        }
        BlockPos p = found.getFirst();
        return new Object[] { p.getX(), p.getY(), p.getZ(), found.getSecond().getRegisteredName() };
    }

    private static String strip(String id) {
        int i = id.indexOf(':');
        return i < 0 ? id : id.substring(i + 1);
    }

    /** The level's height, all findClosestBiome3d reads of it (its min_y and max_y). */
    private static final class Height implements LevelReader {

        private final Terrain26 terrain;

        Height(Terrain26 terrain) {
            this.terrain = terrain;
        }

        @Override
        public int getMinY() {
            return terrain.getMinY();
        }

        @Override
        public int getHeight() {
            return terrain.getGenDepth();
        }

        @Override
        public ChunkAccess getChunk(int chunkX, int chunkZ) {
            return null;
        }

        @Override
        public boolean hasChunk(int chunkX, int chunkZ) {
            return false;
        }

        @Override
        public int getHeight(Heightmap.Types type, int x, int z) {
            return getMinY();
        }

        @Override
        public Holder<Biome> getBiome(BlockPos pos) {
            return terrain.biomeAt(pos.getX(), pos.getY(), pos.getZ());
        }

        @Override
        public int getSeaLevel() {
            return terrain.getSeaLevel();
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return Blocks.VOID_AIR.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }
    }
}
