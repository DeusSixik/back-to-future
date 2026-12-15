package com.futureold.worldgen.platform;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * The first light of the chunks {@link ChunkProvider26} makes itself (without ExtendedHeight), in place of
 * Chunk.func_150809_p: 26.4's light reaches every block, 1.7.10's first light of a column stops under y 63 at the first
 * opaque block (caves and ravine walls open to the side stayed dark) and looks at no block's meta (lit copper bulbs,
 * trial spawners).
 * <p>
 * A chunk is lit when the chunks within two of it are in the world (mixins/early/MixinWorld asks no sooner): its own
 * light and that of the eight next to it, which reaches into it. Then it goes to the clients, whole: other mods'
 * populate has been in all of them too.
 */
final class FirstLight {

    private final ChunkProvider26 provider;
    /** Chunks whose own light is spread and that wait for their neighbours' (Chunk.isLightPopulated comes then). */
    private final Set<Long> spread = new HashSet<>();

    FirstLight(ChunkProvider26 provider) {
        this.provider = provider;
    }

    private static long key(Chunk c) {
        return (long) c.xPosition << 32 | c.zPosition & 0xFFFFFFFFL;
    }

    void forget(Chunk chunk) {
        spread.remove(key(chunk));
    }

    /**
     * In place of Chunk.func_150809_p; true: done here, now or at a later tick. Its first call is
     * ChunkProviderServer.populate's, before other mods' populate: as 1.7.10's it only marks the chunk populated (else
     * it would be populated again with each neighbour, and never ticked, lit or sent). The chunk's ticks
     * (func_150804_b) ask then, until the neighbours are there.
     */
    boolean light(Chunk chunk) {
        if (!chunk.isTerrainPopulated) {
            chunk.isTerrainPopulated = true;
            chunk.setChunkModified();
            return true;
        }
        World world = provider.world;
        int cx = chunk.xPosition, cz = chunk.zPosition;
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (!world.getChunkProvider().chunkExists(cx + dx, cz + dz)) {
                    return true;
                }
            }
        }
        LightSpread block = new LightSpread(world, EnumSkyBlock.Block);
        LightSpread sky = world.provider.hasNoSky ? null : new LightSpread(world, EnumSkyBlock.Sky);
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                Chunk c = world.getChunkFromChunkCoords(cx + dx, cz + dz);
                if (c.isLightPopulated || !spread.add(key(c))) {
                    continue;
                }
                seedBlocks(c, block);
                if (sky != null) {
                    seedSky(c, sky);
                }
            }
        }
        block.spread();
        if (sky != null) {
            sky.spread();
        }
        chunk.isLightPopulated = true;
        chunk.setChunkModified();
        return true;
    }

    private void seedBlocks(Chunk c, LightSpread light) {
        int x0 = c.xPosition << 4, z0 = c.zPosition << 4;
        for (ExtendedBlockStorage s : c.getBlockStorageArray()) {
            if (s == null || s.isEmpty()) {
                continue;
            }
            int y0 = s.getYLocation();
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        if (s.getBlockByExtId(x, y, z)
                            .getLightValue() > 0) {
                            light.seed(x0 + x, y0 + y, z0 + z);
                        }
                    }
                }
            }
        }
        Map<Integer, int[]> byMeta = provider.takeLights(c.xPosition, c.zPosition);
        if (byMeta != null) {
            for (Map.Entry<Integer, int[]> e : byMeta.entrySet()) {
                int y0 = e.getKey() << 4;
                for (int i : e.getValue()) {
                    light.seed(x0 + (i & 15), y0 + (i >> 8), z0 + (i >> 4 & 15));
                }
            }
        }
    }

    /**
     * The sky's light down every column is in the chunk (generateSkylightMap): it goes aside where a column next to it
     * is covered higher, and from under what lets it through (leaves, water).
     */
    private static void seedSky(Chunk c, LightSpread light) {
        int x0 = c.xPosition << 4, z0 = c.zPosition << 4;
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int h = c.getHeightValue(x, z);
                int around = Math.max(Math.max(height(light, x0 + x - 1, z0 + z), height(light, x0 + x + 1, z0 + z)),
                    Math.max(height(light, x0 + x, z0 + z - 1), height(light, x0 + x, z0 + z + 1)));
                for (int y = h; y < Math.min(around, 256); y++) {
                    light.push(x0 + x, y, z0 + z);
                }
                for (int y = h - 1; y >= 0 && c.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) > 1; y--) {
                    light.push(x0 + x, y, z0 + z);
                }
            }
        }
    }

    private static int height(LightSpread light, int x, int z) {
        Chunk c = light.chunk(x, z);
        return c == null ? 0 : c.getHeightValue(x & 15, z & 15);
    }
}
