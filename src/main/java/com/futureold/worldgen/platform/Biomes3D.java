package com.futureold.worldgen.platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.futureold.network.SignNet;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.world.level.biome.Biome;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The biomes of a world "Default (26.3)" in three dimensions, as 26.3's chunks keep them: one a quart (4×4×4 blocks,
 * 64 a section; index section << 6 | x << 4 | y << 2 | z, as ChunkAccess), as 1.7.10 biome ids ({@link LegacyBiome}).
 * 1.7.10's column biome is the one at the column's surface (its top block); the rest — the caves' biomes under it,
 * deep dark, lush and dripstone caves — is this. The generator gives them ({@link ChunkProvider26}), the chunk keeps
 * them (tag {@value #TAG} of its Level; a chunk made before has them anew from 26.3's biome source, its column biomes
 * too), each client watching the chunk gets them (SignNet.Biomes3DMsg), and ExtendedHeight asks them as the biome at a
 * point ({@link WorldType26}'s IBiomeAtProvider: grass and foliage colors, sky, weather, spawns, F3).
 * <p>
 * Not as 26.3: a point's biome is its quart's, without BiomeManager's fuzzy zoom (the client has no seed); the column
 * biome is the quart's at the surface, the same.
 */
public final class Biomes3D {

    public static final String TAG = "futureold:Biomes3D";
    private static final int MIN_Y = WorldType26.MIN_Y;
    private static final int SECTIONS = (WorldType26.MAX_Y + 1 - MIN_Y) >> 4;
    public static final int SIZE = SECTIONS << 6;

    /** The world's overworld on each side: chunk → quarts. */
    private static final Map<Long, byte[]> SERVER = new ConcurrentHashMap<>();
    private static final Map<Long, byte[]> CLIENT = new ConcurrentHashMap<>();

    /** The chunk asked last on each side (asked for every block's colors: no map lookup each time). */
    private static volatile Last lastClient, lastServer;

    private static final class Last {

        final long key;
        final byte[] quarts;

        Last(long key, byte[] quarts) {
            this.key = key;
            this.quarts = quarts;
        }
    }

    private Biomes3D() {}

    public static long key(int cx, int cz) {
        return (long) cx << 32 | cz & 0xFFFFFFFFL;
    }

    /** The overworld of a world "Default (26.3)" (both sides). */
    public static boolean is26(World world) {
        return WorldType26.INSTANCE != null && world != null
            && world.provider.dimensionId == 0
            && world.getWorldInfo()
                .getTerrainType() == WorldType26.INSTANCE;
    }

    private static int index(int x, int y, int z) {
        y = Math.max(MIN_Y, Math.min(WorldType26.MAX_Y, y));
        return (y - MIN_Y) >> 4 << 6 | (x >> 2 & 3) << 4 | (y >> 2 & 3) << 2 | (z >> 2 & 3);
    }

    /** The biome at a block, or null when its chunk's are not known (then the column's). */
    public static BiomeGenBase at(World world, int x, int y, int z) {
        long k = key(x >> 4, z >> 4);
        boolean client = world.isRemote;
        Last last = client ? lastClient : lastServer;
        byte[] q;
        if (last != null && last.key == k) {
            q = last.quarts;
        } else {
            q = (client ? CLIENT : SERVER).get(k);
            if (q == null) {
                return null;
            }
            if (client) {
                lastClient = new Last(k, q);
            } else {
                lastServer = new Last(k, q);
            }
        }
        return BiomeGenBase.getBiomeGenArray()[q[index(x, y, z)] & 255];
    }

    /**
     * The biome at a point of any block access (a world, or the client's render cache of one): in a world "Default
     * (26.3)" (its columns are 26.3's biomes) the point's, else the column's. For the mod's own colors and weather;
     * vanilla's ExtendedHeight redirects.
     */
    public static BiomeGenBase point(net.minecraft.world.IBlockAccess access, int x, int y, int z) {
        BiomeGenBase column = access.getBiomeGenForCoords(x, z);
        if (!(column instanceof LegacyBiome)) {
            return column;
        }
        // a render cache is the client's
        byte[] q = (!(access instanceof World) || ((World) access).isRemote ? CLIENT : SERVER).get(key(x >> 4, z >> 4));
        return q == null ? column : BiomeGenBase.getBiomeGenArray()[q[index(x, y, z)] & 255];
    }

    // ------------------------------------------------------------------ making them

    /** The 1.7.10 id of a 26.3 biome (plains for one not in the mod). */
    public static byte id(Holder<Biome> biome) {
        LegacyBiome b = LegacyBiome.of(biome.getRegisteredName());
        return (byte) (b == null ? BiomeGenBase.plains.biomeID : b.biomeID);
    }

    /** A chunk's quarts from a 26.3 biome of quart coordinates (the chunk's own, or the biome source's). */
    public static byte[] quarts(int cx, int cz, QuartBiomes biomes) {
        byte[] q = new byte[SIZE];
        for (int s = 0; s < SECTIONS; s++) {
            int qy0 = (MIN_Y >> 2) + (s << 2);
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    for (int z = 0; z < 4; z++) {
                        q[s << 6 | x << 4 | y << 2 | z] = id(biomes.get((cx << 2) + x, qy0 + y, (cz << 2) + z));
                    }
                }
            }
        }
        return q;
    }

    public interface QuartBiomes {

        Holder<Biome> get(int quartX, int quartY, int quartZ);
    }

    /** The column biome of local (x, z) whose top block is at y: the quart's there. */
    public static BiomeGenBase column(byte[] q, int x, int y, int z) {
        return BiomeGenBase.getBiomeGenArray()[q[index(x, y, z)] & 255];
    }

    /** The generator made a chunk (a worker thread): kept until it is saved unloaded. */
    static void generated(int cx, int cz, byte[] q) {
        SERVER.put(key(cx, cz), q);
        lastServer = null;
    }

    // ------------------------------------------------------------------ the client

    /**
     * A chunk's quarts arrived (the client's main thread): the sections where a quart differs from its column's biome
     * (caves) drawn again.
     */
    public static void received(World world, int cx, int cz, byte[] q) {
        if (q.length != SIZE) {
            return;
        }
        CLIENT.put(key(cx, cz), q);
        lastClient = null;
        if (world == null || !world.getChunkProvider()
            .chunkExists(cx, cz)) {
            return;
        }
        byte[] columns = world.getChunkFromChunkCoords(cx, cz)
            .getBiomeArray();
        for (int s = 0; s < SECTIONS; s++) {
            for (int i = s << 6; i < s + 1 << 6; i++) {
                int x = i >> 4 & 3, z = i & 3;
                if (columns[(z << 2) << 4 | x << 2] != q[i]) {
                    int y = MIN_Y + (s << 4);
                    world.markBlockRangeForRenderUpdate(cx << 4, y, cz << 4, (cx << 4) + 15, y + 15, (cz << 4) + 15);
                    break;
                }
            }
        }
    }

    // ------------------------------------------------------------------ events

    public static final class Events {

        @SubscribeEvent
        public void onDataLoad(ChunkDataEvent.Load event) {
            World world = event.world;
            if (world == null || world.isRemote || !is26(world)) {
                return;
            }
            Chunk chunk = event.getChunk();
            NBTTagCompound level = event.getData()
                .getCompoundTag("Level");
            if (level.hasKey(TAG, 7) && level.getByteArray(TAG).length == SIZE) {
                SERVER.put(key(chunk.xPosition, chunk.zPosition), level.getByteArray(TAG));
                lastServer = null;
                return;
            }
            // made before the biomes: 26.3's biome source gives them, and the columns theirs at the surface
            Terrain26 terrain = Locate26.terrain(world);
            if (terrain == null) {
                return;
            }
            byte[] q = quarts(chunk.xPosition, chunk.zPosition, terrain::uncachedNoiseBiome);
            byte[] columns = chunk.getBiomeArray();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    columns[z << 4 | x] = (byte) column(q, x, chunk.getHeightValue(x, z) - 1, z).biomeID;
                }
            }
            chunk.setChunkModified();
            SERVER.put(key(chunk.xPosition, chunk.zPosition), q);
            lastServer = null;
        }

        @SubscribeEvent
        public void onDataSave(ChunkDataEvent.Save event) {
            World world = event.world;
            if (world == null || world.isRemote || !is26(world)) {
                return;
            }
            Chunk chunk = event.getChunk();
            long k = key(chunk.xPosition, chunk.zPosition);
            byte[] q = SERVER.get(k);
            if (q != null) {
                event.getData()
                    .getCompoundTag("Level")
                    .setByteArray(TAG, q);
                // saved as it unloads (1.7.10 unloads, then saves)
                if (!chunk.isChunkLoaded) {
                    SERVER.remove(k);
                    lastServer = null;
                }
            }
        }

        @SubscribeEvent
        public void onWatch(ChunkWatchEvent.Watch event) {
            EntityPlayerMP player = event.player;
            if (!is26(player.worldObj)) {
                return;
            }
            byte[] q = SERVER.get(key(event.chunk.chunkXPos, event.chunk.chunkZPos));
            if (q != null) {
                SignNet.sendBiomes3D(player, event.chunk.chunkXPos, event.chunk.chunkZPos, q);
            }
        }

        @SubscribeEvent
        public void onUnload(ChunkEvent.Unload event) {
            if (event.world.isRemote && is26(event.world)) {
                CLIENT.remove(key(event.getChunk().xPosition, event.getChunk().zPosition));
                lastClient = null;
            }
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            if (!is26(event.world)) {
                return;
            }
            if (event.world.isRemote) {
                CLIENT.clear();
                lastClient = null;
            } else if (event.world instanceof WorldServer) {
                SERVER.clear();
                lastServer = null;
            }
        }
    }
}
