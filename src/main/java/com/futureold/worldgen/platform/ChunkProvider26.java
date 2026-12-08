package com.futureold.worldgen.platform;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

import com.futureold.compat.Waterlog;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkAccess;

import io.github.extendedheight.api.ExtendedHeight;
import io.github.extendedheight.api.gen.ColumnContext;
import io.github.extendedheight.api.gen.IParallelTerrain;
import io.github.extendedheight.api.gen.ParallelTerrain;
import io.github.extendedheight.api.gen.SectionContext;
import io.github.extendedheight.api.gen.SectionWriter;

/**
 * The chunk generator of the world type "Default (26.3)" ({@link WorldType26}): 26.3's chunk ({@link Terrain26}) in
 * ExtendedHeight's worker threads (its fast API, {@link IParallelTerrain}), written into 1.7.10's sections as the mod's
 * blocks ({@link LegacyStates}). Loaded only with ExtendedHeight.
 * <p>
 * 26.3 makes a chunk whole (its noise is sampled for the column); the library asks for a column and then its sections,
 * in one thread: the column's chunk is kept from {@link #generateColumn} until its last section is written (made again
 * if a section comes alone, the same chunk: it is a function of the seed and position).
 * <p>
 * A 26.3 block holding water (seagrass, kelp, a block with waterlogged=true: its fluid state is water) holds it in
 * 1.7.10 through Waterlogging ({@link Waterlog}): the positions are kept while the sections are written and the water is
 * put into the chunk when the library has assembled it ({@link #onChunkAssembled}). A block that is not in the mod
 * (air in 1.7.10) leaves its water; one that cannot hold water stays dry.
 * <p>
 * The fluids 26.3 marks for post processing (an aquifer's or a carver's water with room to flow, a fluid a feature
 * asked a tick for) are ticked when the chunk is loaded, as LevelChunk.postProcessGeneration does ({@link Wake}). They
 * are written still; on the chunk's load a fluid that can flow (or touches the other fluid) becomes 1.7.10's flowing one
 * with its tick, as BlockStaticLiquid.setNotStationary does. A source 26.3 ticks with nowhere to go stays as it is; in
 * 1.7.10 a flowing one turns still on its tick, a block change every one of them sent to the clients, whose light it
 * then rechecks (hundreds a chunk: a flight over new land froze the client).
 */
public final class ChunkProvider26 implements IChunkProvider, IParallelTerrain {

    static {
        // as 26.3's Bootstrap: the registries (with Fluids and Blocks) before anything naming a block
        com.futureold.worldgen.core.registries.BuiltInRegistries.bootstrap();
    }

    private final World world;
    private final Terrain26 terrain;
    private final Decorations26 decorations;
    private final Map<Long, ChunkAccess> columns = new ConcurrentHashMap<>();
    /** Per column, per section y: the waterlogged positions written (x | z << 4 | y << 8, local), until assembled. */
    private final Map<Long, Map<Integer, int[]>> waterlogged = new ConcurrentHashMap<>();
    private static final LegacyStates.Legacy WATER = LegacyStates.of(Blocks.WATER.defaultBlockState());
    /** Per column, per section y: the fluids to tick on load (x | z << 4 | y << 8, local), until loaded. */
    private final Map<Long, Map<Integer, int[]>> toWake = new ConcurrentHashMap<>();
    /** Per column, per section y: the blocks with a tile entity (BlockEntities26.key), until assembled. */
    private final Map<Long, Map<Integer, int[]>> tiles = new ConcurrentHashMap<>();
    /** Per column: what generation wrote into its block entities (a chest's loot, a spawner's mob), until assembled. */
    private final Map<Long, Map<Integer, BlockEntities26.Gen>> blockEntities = new ConcurrentHashMap<>();
    /** Per column: the mobs generation placed (Entities26), until the chunk is in the world. */
    private final Map<Long, java.util.List<com.futureold.worldgen.nbt.CompoundTag>> entities = new ConcurrentHashMap<>();

    public ChunkProvider26(World world) {
        this.world = world;
        this.terrain = new Terrain26(world.getSeed());
        this.decorations = new Decorations26(terrain);
    }

    /** The world's chunks after FEATURES (its spawn is found in them, Spawn26). */
    Decorations26 decorations() {
        return decorations;
    }

    private static long key(int cx, int cz) {
        return (long) cx << 32 | cz & 0xFFFFFFFFL;
    }

    // ---- IParallelTerrain (worker threads) ----

    @Override
    public void generateColumn(ColumnContext ctx) {
        boolean server = "Server thread".equals(Thread.currentThread().getName());
        long t0 = System.nanoTime();
        aheadOf(ctx.cx(), ctx.cz());
        ChunkAccess chunk = decorations.finished(ctx.cx(), ctx.cz());
        if (server) {
            timed(System.nanoTime() - t0);
        }
        Map<Integer, BlockEntities26.Gen> gens = BlockEntities26.of(chunk);
        if (gens != null) {
            blockEntities.put(key(ctx.cx(), ctx.cz()), gens);
        }
        java.util.List<com.futureold.worldgen.nbt.CompoundTag> mobs = Entities26.of(chunk);
        if (mobs != null) {
            entities.put(key(ctx.cx(), ctx.cz()), mobs);
        }
        int top = chunk.getHighestFilledSectionIndex();
        if (top < 0) {
            ctx.setSectionRange(1, 0);
        } else {
            ctx.setSectionRange(chunk.getSectionYFromSectionIndex(0), chunk.getSectionYFromSectionIndex(top));
            columns.put(key(ctx.cx(), ctx.cz()), chunk);
        }
        // 26.3's biomes by quarts (Biomes3D); a column's is the one at its top block
        byte[] quarts = Biomes3D.quarts(ctx.cx(), ctx.cz(), chunk::getNoiseBiome);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int y = chunk.getHeight(com.futureold.worldgen.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z);
                ctx.setBiome(x, z, Biomes3D.column(quarts, x, y, z));
            }
        }
        Biomes3D.generated(ctx.cx(), ctx.cz(), quarts);
    }

    @Override
    public void generateSection(SectionContext ctx) {
        long key = key(ctx.cx(), ctx.cz());
        ChunkAccess chunk = columns.get(key);
        if (chunk == null) {
            chunk = decorations.finished(ctx.cx(), ctx.cz());
        }
        int index = chunk.getSectionIndexFromSectionY(ctx.sy());
        if (index == chunk.getHighestFilledSectionIndex()) {
            columns.remove(key);
        }
        if (index < 0 || index >= chunk.getSectionsCount()) {
            return;
        }
        BlockState[] section = chunk.section(index);
        if (section == null) {
            return;
        }
        SectionWriter w = ctx.writer();
        java.util.BitSet postProcess = postProcessing(chunk, ctx.cx(), ctx.cz(), ctx.sy());
        int[] wake = null;
        int wakes = 0;
        int[] water = null;
        int waters = 0;
        int[] tile = null;
        int tileCount = 0;
        for (int i = 0; i < 4096; i++) {
            BlockState s = section[i];
            if (s != null && !s.isAir()) {
                LegacyStates.Legacy l = LegacyStates.of(s);
                if (postProcess != null && postProcess.get(i) && (l.block == net.minecraft.init.Blocks.water || l.block == net.minecraft.init.Blocks.lava)) {
                    // LevelChunk.postProcessGeneration: the fluid ticks on load (Wake), still until then
                    w.set(i & 15, i >> 8, i >> 4 & 15, l.block, l.meta);
                    if (wake == null) {
                        wake = new int[64];
                    } else if (wakes == wake.length) {
                        wake = java.util.Arrays.copyOf(wake, wakes * 2);
                    }
                    wake[wakes++] = i;
                    continue;
                }
                if (Waterlog.LOADED && l != WATER && !s.getFluidState().isEmpty() && s.getFluidState().is(FluidTags.WATER)) {
                    if (l == LegacyStates.AIR) {
                        l = WATER;
                    } else if (Waterlog.canHold(l.block, l.meta)) {
                        if (water == null) {
                            water = new int[64];
                        } else if (waters == water.length) {
                            water = java.util.Arrays.copyOf(water, waters * 2);
                        }
                        water[waters++] = i;
                    }
                }
                if (l != LegacyStates.AIR) {
                    w.set(i & 15, i >> 8, i >> 4 & 15, l.block, l.meta);
                    if (l.block.hasTileEntity(l.meta)) {
                        if (tile == null) {
                            tile = new int[16];
                        } else if (tileCount == tile.length) {
                            tile = java.util.Arrays.copyOf(tile, tileCount * 2);
                        }
                        tile[tileCount++] = BlockEntities26.key(i & 15, ctx.sy() << 4 | i >> 8, i >> 4 & 15);
                    }
                }
            }
        }
        if (water != null) {
            waterlogged.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).put(ctx.sy(), java.util.Arrays.copyOf(water, waters));
        }
        if (tile != null) {
            tiles.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).put(ctx.sy(), java.util.Arrays.copyOf(tile, tileCount));
        }
        if (wake != null) {
            toWake.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).put(ctx.sy(), java.util.Arrays.copyOf(wake, wakes));
        }
    }

    /** The chunk's positions marked for post processing in section sy (index y << 8 | z << 4 | x), or null. */
    private static java.util.BitSet postProcessing(ChunkAccess chunk, int cx, int cz, int sy) {
        java.util.BitSet out = null;
        for (com.futureold.worldgen.core.BlockPos p : chunk.postProcessing()) {
            if (p.getY() >> 4 == sy && p.getX() >> 4 == cx && p.getZ() >> 4 == cz) {
                if (out == null) {
                    out = new java.util.BitSet(4096);
                }
                out.set((p.getY() & 15) << 8 | (p.getZ() & 15) << 4 | p.getX() & 15);
            }
        }
        return out;
    }

    /**
     * The post processing's fluid ticks of a chunk of a world "Default (26.3)", once it and the chunks next to it are
     * in the world (26.3 ticks a chunk's fluids when it is full, with its neighbours loaded): a 1.7.10 fluid flowing
     * into a chunk not loaded makes it, whose own fluids then woke at once would make the next (a flight over new
     * chunks made a chain of them). The ticks of a chunk waiting are kept until they are scheduled. The mobs generation
     * placed in the chunk go into the world then too ({@link Entities26}).
     */
    public static final class Wake {

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onLoad(net.minecraftforge.event.world.ChunkEvent.Load event) {
            World world = event.world;
            if (world.isRemote || !(world instanceof net.minecraft.world.WorldServer)
                || !(((net.minecraft.world.WorldServer) world).theChunkProviderServer.currentChunkProvider instanceof ChunkProvider26)) {
                return;
            }
            ChunkProvider26 provider = (ChunkProvider26) ((net.minecraft.world.WorldServer) world).theChunkProviderServer.currentChunkProvider;
            Chunk chunk = event.getChunk();
            if (!provider.entities.isEmpty()) {
                java.util.List<com.futureold.worldgen.nbt.CompoundTag> mobs = provider.entities.remove(key(chunk.xPosition, chunk.zPosition));
                if (mobs != null) {
                    Entities26.spawn(world, chunk, mobs);
                }
            }
            if (provider.toWake.isEmpty()) {
                return;
            }
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    tryWake(provider, (net.minecraft.world.WorldServer) world, chunk.xPosition + dx, chunk.zPosition + dz);
                }
            }
        }

        private static void tryWake(ChunkProvider26 provider, net.minecraft.world.WorldServer world, int cx, int cz) {
            long k = key(cx, cz);
            if (!provider.toWake.containsKey(k)) {
                return;
            }
            net.minecraft.world.gen.ChunkProviderServer loaded = world.theChunkProviderServer;
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (!loaded.chunkExists(cx + dx, cz + dz)) {
                        return;
                    }
                }
            }
            Map<Integer, int[]> sections = provider.toWake.remove(k);
            if (sections == null) {
                return;
            }
            int x0 = cx << 4, z0 = cz << 4;
            for (Map.Entry<Integer, int[]> e : sections.entrySet()) {
                int y0 = e.getKey() << 4;
                for (int i : e.getValue()) {
                    int x = x0 + (i & 15), y = y0 + (i >> 8), z = z0 + (i >> 4 & 15);
                    net.minecraft.block.Block b = world.getBlock(x, y, z);
                    if ((b == net.minecraft.init.Blocks.water || b == net.minecraft.init.Blocks.lava) && canFlow(world, x, y, z, b)) {
                        // BlockStaticLiquid.setNotStationary
                        net.minecraft.block.Block flowing = b == net.minecraft.init.Blocks.water ? net.minecraft.init.Blocks.flowing_water : net.minecraft.init.Blocks.flowing_lava;
                        world.setBlock(x, y, z, flowing, world.getBlockMetadata(x, y, z), 2);
                        world.scheduleBlockUpdate(x, y, z, flowing, flowing.tickRate(world));
                    }
                }
            }
        }
    }

    /**
     * Whether a fluid's tick would change something: below or beside it a block it flows into (not one that stops it,
     * nor its own source), its own fluid lower than a source, or the other fluid (they meet).
     */
    private static boolean canFlow(World world, int x, int y, int z, net.minecraft.block.Block fluid) {
        net.minecraft.block.material.Material own = fluid.getMaterial();
        int[][] sides = { { 0, -1, 0 }, { 1, 0, 0 }, { -1, 0, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        for (int[] d : sides) {
            int nx = x + d[0], ny = y + d[1], nz = z + d[2];
            if (com.futureold.compat.Height.isOutside(world, ny)) {
                continue;
            }
            net.minecraft.block.Block n = world.getBlock(nx, ny, nz);
            net.minecraft.block.material.Material m = n.getMaterial();
            if (m.isLiquid()) {
                if (m != own || world.getBlockMetadata(nx, ny, nz) != 0) {
                    return true;
                }
            } else if (!m.blocksMovement() && m != net.minecraft.block.material.Material.portal
                && !(n instanceof net.minecraft.block.BlockDoor) && n != net.minecraft.init.Blocks.standing_sign
                && n != net.minecraft.init.Blocks.ladder && n != net.minecraft.init.Blocks.reeds) {
                // BlockDynamicLiquid.func_149807_p: what does not stop a flow
                return true;
            }
        }
        return false;
    }

    /**
     * 26.3's light engine lights every block: a cave open to the side below y 63 gets sky light. 1.7.10's first light
     * of a column stops below 63 at the first opaque block, which left such caves and ravine walls dark (and the client
     * then relit them with a whole BFS per check: freezes).
     */
    @Override
    public boolean lightsWholeColumn() {
        return true;
    }

    /**
     * The tile entities of the blocks that have one ({@link BlockEntities26}) and the water of the 26.3 blocks that
     * hold it (server thread, the chunk not in the world yet); the column's chunk is done for the decorations
     * ({@link Decorations26#placed}).
     */
    @Override
    public void onChunkAssembled(World world, Chunk chunk) {
        decorations.placed(chunk.xPosition, chunk.zPosition);
        long k = key(chunk.xPosition, chunk.zPosition);
        Map<Integer, BlockEntities26.Gen> gens = blockEntities.remove(k);
        Map<Integer, int[]> withTiles = tiles.remove(k);
        if (withTiles != null) {
            for (int[] positions : withTiles.values()) {
                BlockEntities26.place(world, chunk, positions, gens);
            }
        }
        Map<Integer, int[]> sections = waterlogged.remove(k);
        if (sections == null) {
            return;
        }
        for (Map.Entry<Integer, int[]> e : sections.entrySet()) {
            int baseY = e.getKey() << 4;
            for (int i : e.getValue()) {
                Waterlog.setWaterlogged(chunk, i & 15, baseY + (i >> 8), i >> 4 & 15);
            }
        }
    }

    // ---- IChunkProvider (main thread) ----

    /** How far around a chunk asked for now the worker threads are given the chunks not loaded yet. */
    private static final int AHEAD = 6;

    /**
     * ExtendedHeight's server asks for a chunk past this provider (ParallelTerrain.provideChunk in its own mixin): a
     * chunk not ready in its pool is computed on the server thread, one by one (a player joining asks for all in view
     * at once). So when this column is made on the server thread, the chunks around it not loaded yet are handed to the
     * worker threads first: while the server thread makes this one, they make the next.
     */
    private void aheadOf(int cx, int cz) {
        if (!"Server thread".equals(Thread.currentThread().getName())) {
            return;
        }
        IChunkProvider loaded = world.getChunkProvider();
        for (int dx = -AHEAD; dx <= AHEAD; dx++) {
            for (int dz = -AHEAD; dz <= AHEAD; dz++) {
                if ((dx != 0 || dz != 0) && !loaded.chunkExists(cx + dx, cz + dz)) {
                    ParallelTerrain.prefetch(world, this, cx + dx, cz + dz);
                }
            }
        }
    }

    @Override
    public Chunk provideChunk(int cx, int cz) {
        return ParallelTerrain.provideChunk(world, this, cx, cz);
    }

    // ---- timing in the log: the server thread's time in this generator against the time gone by ----

    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("futureold-worldgen");
    private long provided, provideNanos, firstNanos;

    private synchronized void timed(long nanos) {
        long now = System.nanoTime();
        if (provided == 0) {
            firstNanos = now - nanos;
        }
        provided++;
        provideNanos += nanos;
        if (provided % 500 == 0) {
            LOG.info("26.3 terrain: {} chunks made on the server thread (not ready from the workers), {} ms of {} ms since the first ({} ms a chunk)",
                provided, provideNanos / 1000000, (now - firstNanos) / 1000000, String.format("%.1f", provideNanos / 1e6 / provided));
            StringBuilder caller = new StringBuilder();
            StackTraceElement[] st = Thread.currentThread().getStackTrace();
            for (int i = 3; i < Math.min(st.length, 22); i++) {
                caller.append(System.lineSeparator()).append("    at ").append(st[i]);
            }
            LOG.info("26.3 terrain: the last one was asked for by{}", caller);
        }
    }

    @Override
    public Chunk loadChunk(int cx, int cz) {
        return provideChunk(cx, cz);
    }

    @Override
    public boolean chunkExists(int cx, int cz) {
        return true;
    }

    /** The features of 26.3 are the decoration stage's. */
    @Override
    public void populate(IChunkProvider provider, int cx, int cz) {}

    @Override
    public boolean saveChunks(boolean all, IProgressUpdate progress) {
        return true;
    }

    @Override
    public boolean unloadQueuedChunks() {
        return false;
    }

    @Override
    public boolean canSave() {
        return true;
    }

    @Override
    public String makeString() {
        return "Default (26.3)";
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List getPossibleCreatures(EnumCreatureType type, int x, int y, int z) {
        return ExtendedHeight.getBiome(world, x, y, z).getSpawnableList(type);
    }

    /** The eye of ender's stronghold (World.findClosestStructure "Stronghold"): 26.3's, Locate26.eyeOfEnder. */
    @Override
    public ChunkPosition func_147416_a(World world, String name, int x, int y, int z) {
        if (!"Stronghold".equals(name) || !world.getWorldInfo().isMapFeaturesEnabled()) {
            return null;
        }
        com.futureold.worldgen.core.BlockPos found = Locate26.eyeOfEnder(terrain, x, y, z);
        return found == null ? null : new ChunkPosition(found.getX(), found.getY(), found.getZ());
    }

    @Override
    public int getLoadedChunkCount() {
        return 0;
    }

    @Override
    public void recreateStructures(int cx, int cz) {}

    @Override
    public void saveExtraData() {}
}
