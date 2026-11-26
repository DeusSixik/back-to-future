package com.futureold.worldgen.platform;

import java.util.Set;

import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.QuartPos;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.biome.BiomeManager;
import com.futureold.worldgen.world.level.biome.BiomeResolver;
import com.futureold.worldgen.world.level.biome.BiomeSource;
import com.futureold.worldgen.world.level.biome.Climate;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkAccess;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.dimension.DimensionType;
import com.futureold.worldgen.world.level.levelgen.Aquifer;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.NoiseChunk;
import com.futureold.worldgen.world.level.levelgen.NoiseGeneratorSettings;
import com.futureold.worldgen.world.level.levelgen.NoiseSettings;
import com.futureold.worldgen.world.level.levelgen.NoiseSpawnFinder;
import com.futureold.worldgen.world.level.levelgen.RandomState;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;
import com.futureold.worldgen.world.level.levelgen.blending.Blender;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityBufferPool;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySampler;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityVolume;
import com.futureold.worldgen.world.level.levelgen.densityfunction.SamplerContext;
import com.futureold.worldgen.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import com.futureold.worldgen.world.level.levelgen.material.rule.MaterialRule;
import com.google.gson.JsonElement;

/**
 * The overworld of 26.3 for a seed, as its chunk statuses BIOMES, NOISE and SURFACE: {@code ChunkGenerator.doCreateBiomes},
 * {@code NoiseBasedChunkGenerator}'s {@code createFluidPicker}, {@code doFill} and {@code buildSurface}, copied as
 * they are over the ported classes, until the ChunkGenerator stage ports those classes whole. A pure function of the
 * seed and the chunk, safe in any thread. The biome source is the one of 26.3's world preset "normal" for the
 * overworld; a biome of a neighbouring chunk (26.3's region keeps its chunks' biomes) is the same resolver's.
 */
public final class Terrain26 implements ChunkGenerator {

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private final long seed;
    private final NoiseGeneratorSettings settings;
    private final RandomState randomState;
    private final BiomeSource biomeSource;
    private final Aquifer.FluidPicker globalFluidPicker;
    private final BiomeResolver uncachedBiomeResolver;
    private final Set<Holder<Biome>> possibleBiomes;

    public Terrain26(long seed) {
        this.seed = seed;
        this.settings = WorldgenRegistries.registry(Registries.NOISE_SETTINGS).getValueOrThrow(NoiseGeneratorSettings.OVERWORLD);
        this.randomState = RandomState.create(WorldgenRegistries.registry(Registries.NOISE), seed, settings);
        this.biomeSource = overworldBiomeSource();
        this.globalFluidPicker = createFluidPicker(settings);
        this.uncachedBiomeResolver = biomeSource.createUncachedResolver(randomState);
        this.possibleBiomes = biomeSource.possibleBiomes();
    }

    /** world_preset/normal.json: dimensions."minecraft:overworld".generator.biome_source. */
    private static BiomeSource overworldBiomeSource() {
        JsonElement preset = DataPack.read("minecraft", "worldgen/world_preset/normal.json");
        JsonElement source = preset.getAsJsonObject().getAsJsonObject("dimensions").getAsJsonObject("minecraft:overworld")
            .getAsJsonObject("generator").get("biome_source");
        return BiomeSource.CODEC.decodeJson(source).getOrThrow(m -> new IllegalStateException("Bad biome source: " + m));
    }

    public NoiseGeneratorSettings settings() {
        return settings;
    }

    public RandomState randomState() {
        return randomState;
    }

    public BiomeSource biomeSource() {
        return biomeSource;
    }

    // ---- ChunkGenerator ----

    @Override
    public int getMinY() {
        return settings.noiseSettings().minY();
    }

    @Override
    public int getGenDepth() {
        return settings.noiseSettings().height();
    }

    @Override
    public int getSeaLevel() {
        return settings.seaLevel();
    }

    // NoiseBasedChunkGenerator.createFluidPicker
    private static Aquifer.FluidPicker createFluidPicker(final NoiseGeneratorSettings settings) {
        Aquifer.FluidStatus lavaStatus = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        int seaLevel = settings.seaLevel();
        Aquifer.FluidStatus seaStatus = new Aquifer.FluidStatus(seaLevel, settings.defaultFluid());
        Aquifer.FluidStatus emptyStatus = new Aquifer.FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());
        return (x, y, z) -> {
            if (SharedConstants.DEBUG_DISABLE_FLUID_GENERATION) {
                return emptyStatus;
            } else {
                return y < Math.min(-54, seaLevel) ? lavaStatus : seaStatus;
            }
        };
    }

    /** NoiseBasedChunkGenerator.getOrigin: the chunk 26.3 puts a new world's spawn in (spawn targets of the noise). */
    public ChunkPos getOrigin() {
        SamplerContext samplerContext = SamplerContext.builder().enableCaches().build();
        return ChunkPos.containing(NoiseSpawnFinder.findSpawnPosition(settings.spawnTarget(), randomState.samplersWithContext(samplerContext)));
    }

    /**
     * MinecraftServer.setInitialSpawn: the origin chunk's (8, 8) at the top of its column (WORLD_SURFACE; 26.3 then lets
     * PlayerSpawnFinder pick a block nearby, which is not ported yet).
     */
    public BlockPos initialSpawn() {
        ChunkPos origin = getOrigin();
        ChunkAccess chunk = buildTerrain(origin.x(), origin.z());
        int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, 8, 8) + 1;
        return new BlockPos(origin.getMinBlockX() + 8, y, origin.getMinBlockZ() + 8);
    }

    /** The biome at a block, as 26.3's level gives it (the noise biome, zoomed by BiomeManager). */
    public Holder<Biome> biomeAt(int x, int y, int z) {
        return new BiomeManager(this::noiseBiome, BiomeManager.obfuscateSeed(seed)).getBiome(new BlockPos(x, y, z));
    }

    /** WorldGenRegion's noise biome outside the chunk: the uncached resolver, at the height a chunk keeps. */
    private Holder<Biome> noiseBiome(int quartX, int quartY, int quartZ) {
        int quartMinY = QuartPos.fromBlock(getMinY());
        int quartMaxY = quartMinY + QuartPos.fromBlock(getGenDepth()) - 1;
        return uncachedBiomeResolver.getNoiseBiome(quartX, Math.max(quartMinY, Math.min(quartMaxY, quartY)), quartZ);
    }

    /** The chunk as 26.3 has it after SURFACE (then CARVERS). */
    public ChunkAccess buildTerrain(int chunkX, int chunkZ) {
        NoiseSettings noise = settings.noiseSettings();
        ChunkAccess chunk = new ChunkAccess(new ChunkPos(chunkX, chunkZ), noise.minY(), noise.height());
        doCreateBiomes(chunk);
        ChunkPos pos = chunk.getPos();
        DensityVolume volume = new DensityVolume(16, noise.height(), 16, pos.getMinBlockX(), noise.minY(), pos.getMinBlockZ());
        try (NoiseChunk noiseChunk = new NoiseChunk(randomState, null, settings, globalFluidPicker, Blender.empty(), volume)) {
            doFill(noiseChunk, chunk);
            MaterialRule materialRule = settings.materialRule().value();
            buildSurface(chunk, noiseChunk, materialRule);
        }
        return chunk;
    }

    // ChunkGenerator.doCreateBiomes
    private void doCreateBiomes(final ChunkAccess protoChunk) {
        DensityBufferPool bufferPool = randomState.acquireDensityBufferPool();

        try {
            Climate.Sampler climateSampler = randomState.createClimateSampler(SamplerContext.builder().enableCaches().useBufferArena(bufferPool).build());
            ChunkPos pos = protoChunk.getPos();
            BiomeResolver biomeResolver = this.biomeSource
                .createResolverForChunk(
                    climateSampler,
                    QuartPos.fromBlock(pos.getMinBlockX()),
                    QuartPos.fromBlock(protoChunk.getMinY()),
                    QuartPos.fromBlock(pos.getMinBlockZ()),
                    QuartPos.fromBlock(16),
                    QuartPos.fromBlock(protoChunk.getHeight()),
                    QuartPos.fromBlock(16)
                );
            protoChunk.fillBiomesFromNoise(biomeResolver);
        } finally {
            randomState.releaseDensityBufferPool(bufferPool);
        }
    }

    // NoiseBasedChunkGenerator.buildSurface, with the region's biome manager (this chunk's biomes, the others' by the
    // resolver) and every biome of the source as the possible ones (26.3: those of the 3×3 chunks; a larger set only
    // keeps more rules in play, it does not change what they place)
    private void buildSurface(final ChunkAccess protoChunk, final NoiseChunk noiseChunk, final MaterialRule materialRule) {
        if (!SharedConstants.debugVoidTerrain(protoChunk.getPos()) && !SharedConstants.DEBUG_DISABLE_SURFACE) {
            ChunkPos own = protoChunk.getPos();
            java.util.Map<Long, Holder<Biome>> neighbours = new java.util.HashMap<>();
            BiomeManager biomeManager = new BiomeManager((qx, qy, qz) -> QuartPos.toSection(qx) == own.x() && QuartPos.toSection(qz) == own.z()
                ? protoChunk.getNoiseBiome(qx, qy, qz)
                : neighbours.computeIfAbsent(BlockPos.asLong(qx, qy, qz), k -> noiseBiome(qx, qy, qz)), BiomeManager.obfuscateSeed(seed));
            WorldGenerationContext context = new WorldGenerationContext(this, protoChunk.getHeightAccessorForGeneration());
            randomState.surfaceSystem().buildSurface(randomState, biomeManager, context, protoChunk, noiseChunk, materialRule, possibleBiomes);
        }
    }

    // NoiseBasedChunkGenerator.doFill (the section writes as ChunkAccess.setBlockState)
    private void doFill(final NoiseChunk noiseChunk, final ChunkAccess chunk) {
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        Aquifer aquifer = noiseChunk.aquifer();
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        DensityVolume volume = noiseChunk.volume();
        DensitySampler.Bound finalDensity = noiseChunk.cachingSamplers().get(this.settings.noiseRouter().finalDensity());

        try (ScopedDensityBuffer densityBuffer = finalDensity.sampleVolume(volume)) {
            for (int z = 0; z < volume.sizeZ(); z++) {
                int blockZ = volume.blockZ(z);

                for (int x = 0; x < volume.sizeX(); x++) {
                    int blockX = volume.blockX(x);

                    for (int y = volume.sizeY() - 1; y >= 0; y--) {
                        int blockY = volume.blockY(y);
                        float density = densityBuffer.get(volume.indexUnchecked(x, y, z));
                        BlockState state = aquifer.computeSubstance(blockX, blockY, blockZ, density);
                        if (state == null) {
                            state = this.settings.defaultBlock();
                        }

                        if (state != AIR) {
                            blockPos.set(blockX, blockY, blockZ);
                            chunk.setBlockState(blockPos, state, 0);
                            oceanFloor.update(x, blockY, z, state);
                            worldSurface.update(x, blockY, z, state);
                            if (aquifer.shouldScheduleFluidUpdate() && !state.getFluidState().isEmpty()) {
                                chunk.markPosForPostProcessing(blockPos);
                            }
                        }
                    }
                }
            }
        }
    }
}
