package com.futureold.worldgen.platform;

import java.util.Set;

import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;
import com.futureold.worldgen.world.level.levelgen.placement.FeaturePlacer;
import com.futureold.worldgen.world.level.levelgen.XoroshiroRandomSource;
import com.futureold.worldgen.world.level.levelgen.GenerationStep;
import com.futureold.worldgen.world.level.biome.FeatureSorter;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.core.SectionPos;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.QuartPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.world.level.chunk.CarvingMask;
import com.futureold.worldgen.world.level.levelgen.LegacyRandomSource;
import com.futureold.worldgen.world.level.levelgen.RandomSupport;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.carver.WorldCarver;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.biome.BiomeManager;
import com.futureold.worldgen.world.level.biome.BiomeResolver;
import com.futureold.worldgen.world.level.biome.BiomeSource;
import com.futureold.worldgen.world.level.biome.Climate;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkAccess;
import com.futureold.worldgen.world.level.StructureManager;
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
 * The overworld of 26.3 for a seed, as its chunk statuses BIOMES, NOISE, SURFACE and CARVERS: {@code ChunkGenerator.doCreateBiomes},
 * {@code NoiseBasedChunkGenerator}'s {@code createFluidPicker}, {@code doFill}, {@code buildSurface}, {@code generateCarvers} and {@code applyCarvingMask}, copied as
 * they are over the ported classes, until the ChunkGenerator stage ports those classes whole. A pure function of the
 * seed and the chunk, safe in any thread. A dimension of 26.3's world preset "normal" ({@link Dimension}: the
 * overworld, the Nether, the End): its generator's settings and biome source, its dimension type's height (the
 * chunk's; the noise's is the settings'); a biome of a neighbouring chunk (26.3's region keeps its chunks' biomes) is
 * the same resolver's.
 */
public final class Terrain26 implements ChunkGenerator {

    static {
        // as 26.3's Bootstrap: the registries (with Fluids and Blocks) before anything naming a block
        com.futureold.worldgen.core.registries.BuiltInRegistries.bootstrap();
    }

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** A dimension of world_preset/normal.json (its generator, its dimension type). */
    public enum Dimension {
        OVERWORLD("minecraft:overworld"),
        NETHER("minecraft:the_nether"),
        END("minecraft:the_end");

        public final String id;

        Dimension(String id) {
            this.id = id;
        }
    }

    private final long seed;
    private final Dimension dimension;
    /** The dimension type's min_y and height: a chunk's (26.3's proto chunk is the level's height). */
    private final int levelMinY, levelHeight;
    private final NoiseGeneratorSettings settings;
    private final RandomState randomState;
    private final BiomeSource biomeSource;
    private final Aquifer.FluidPicker globalFluidPicker;
    private final BiomeResolver uncachedBiomeResolver;
    private final Set<Holder<Biome>> possibleBiomes;
    private final Structures26 structures;
    /**
     * Chunks' noise biomes, as 26.3's region keeps its chunks' (status BIOMES): made once, then read by the chunk and
     * its neighbours. A pure function of the position, so dropping them (when there are too many) only costs time.
     */
    private final java.util.concurrent.ConcurrentHashMap<Long, Holder<Biome>[]> chunkBiomes = new java.util.concurrent.ConcurrentHashMap<>();

    public Terrain26(long seed) {
        this(seed, Dimension.OVERWORLD);
    }

    public Terrain26(long seed, Dimension dimension) {
        this.seed = seed;
        this.dimension = dimension;
        com.google.gson.JsonObject level = presetDimension(dimension);
        com.google.gson.JsonObject generator = level.getAsJsonObject("generator");
        com.google.gson.JsonObject type = DataPack.read("minecraft", "dimension_type/"
            + com.futureold.worldgen.resources.Identifier.parse(level.get("type").getAsString()).getPath() + ".json").getAsJsonObject();
        this.levelMinY = type.get("min_y").getAsInt();
        this.levelHeight = type.get("height").getAsInt();
        this.settings = WorldgenRegistries.registry(Registries.NOISE_SETTINGS).getValueOrThrow(
            com.futureold.worldgen.resources.ResourceKey.create(Registries.NOISE_SETTINGS,
                com.futureold.worldgen.resources.Identifier.parse(generator.get("settings").getAsString())));
        this.randomState = RandomState.create(WorldgenRegistries.registry(Registries.NOISE), seed, settings);
        this.biomeSource = BiomeSource.CODEC.decodeJson(generator.get("biome_source"))
            .getOrThrow(m -> new IllegalStateException("Bad biome source: " + m));
        this.globalFluidPicker = createFluidPicker(settings);
        this.uncachedBiomeResolver = biomeSource.createUncachedResolver(randomState);
        this.possibleBiomes = biomeSource.possibleBiomes();
        this.featuresPerStep = com.google.common.base.Suppliers.memoize(
            () -> FeatureSorter.buildFeaturesPerStep(java.util.List.copyOf(this.biomeSource.possibleBiomes()), b -> this.getBiomeGenerationSettings(b).features(), true)
        );
        this.structures = new Structures26(this);
    }

    /** The structures of the world (STRUCTURE_STARTS, STRUCTURE_REFERENCES, their part of FEATURES, locate). */
    public Structures26 structures() {
        return structures;
    }

    /** world_preset/normal.json: dimensions.<the dimension> (its type and generator: settings, biome_source). */
    private static com.google.gson.JsonObject presetDimension(Dimension dimension) {
        JsonElement preset = DataPack.read("minecraft", "worldgen/world_preset/normal.json");
        return preset.getAsJsonObject().getAsJsonObject("dimensions").getAsJsonObject(dimension.id);
    }

    public Dimension dimension() {
        return dimension;
    }

    /** The dimension type's min_y: a chunk's bottom. */
    public int levelMinY() {
        return levelMinY;
    }

    /** The dimension type's height: a chunk's. */
    public int levelHeight() {
        return levelHeight;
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
        ChunkAccess chunk = new ChunkAccess(new ChunkPos(chunkX, chunkZ), levelMinY, levelHeight);
        chunk.setBiomes(biomesOf(chunkX, chunkZ));
        ChunkPos pos = chunk.getPos();
        DensityVolume volume = new DensityVolume(16, noise.height(), 16, pos.getMinBlockX(), noise.minY(), pos.getMinBlockZ());
        try (NoiseChunk noiseChunk = new NoiseChunk(randomState, structures.beardifier(pos), settings, globalFluidPicker, Blender.empty(), volume)) {
            doFill(noiseChunk, chunk);
            MaterialRule materialRule = settings.materialRule().value();
            buildSurface(chunk, noiseChunk, materialRule);
            generateCarvers(chunk, noiseChunk, materialRule);
        }
        chunk.terrainDone();
        return chunk;
    }

    // NoiseBasedChunkGenerator.generateCarvers (the carver biome of a source chunk kept like ChunkAccess.carverBiome)
    private void generateCarvers(final ChunkAccess chunk, final NoiseChunk noiseChunk, final MaterialRule materialRule) {
        if (!SharedConstants.DEBUG_DISABLE_CARVERS && !SharedConstants.debugVoidTerrain(chunk.getPos())) {
            BiomeResolver biomeResolver = this.uncachedBiomeResolver;
            WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
            int range = 8;
            ChunkPos pos = chunk.getPos();
            WorldGenerationContext context = new WorldGenerationContext(this, chunk.getHeightAccessorForGeneration());
            int protectedBlocksOnTop = chunk.isUpgrading() ? 0 : 7;
            int maxY = context.getMinGenY() + context.getGenDepth() - 1 - protectedBlocksOnTop;
            CarvingMask mask = new CarvingMask(context.getMinGenY() + 1, maxY);

            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    ChunkPos sourcePos = new ChunkPos(pos.x() + dx, pos.z() + dz);
                    Iterable<Holder<WorldCarver>> carvers = carverBiome(biomeResolver, sourcePos).getGenerationSettings().getCarvers();
                    int index = 0;

                    for (Holder<WorldCarver> carverHolder : carvers) {
                        WorldCarver carver = carverHolder.value();
                        random.setLargeFeatureSeed(randomState.seed() + index, sourcePos.x(), sourcePos.z());
                        if (carver.isStartChunk(random)) {
                            carver.carve(context, random, chunk.getPos(), sourcePos, mask);
                        }

                        index++;
                    }
                }
            }

            if (!mask.isEmpty()) {
                BiomeManager correctBiomeManager = new BiomeManager(biomeResolver, BiomeManager.obfuscateSeed(seed));
                this.applyCarvingMask(chunk, mask, randomState, materialRule, context, noiseChunk, correctBiomeManager::getBiome, null);
            }
        }
    }

    /** Carver biomes of source chunks, as each chunk keeps its own (ChunkAccess.carverBiome): a pure function. */
    private final java.util.concurrent.ConcurrentHashMap<Long, Biome> carverBiomes = new java.util.concurrent.ConcurrentHashMap<>();

    // NoiseBasedChunkGenerator.getBiomeGenerationSettingsForCarver
    private Biome carverBiome(final BiomeResolver biomeResolver, final ChunkPos sourcePos) {
        long key = (long) sourcePos.x() << 32 | sourcePos.z() & 0xFFFFFFFFL;
        Biome b = carverBiomes.get(key);
        if (b == null) {
            int quartX = QuartPos.fromBlock(sourcePos.getMinBlockX());
            int quartZ = QuartPos.fromBlock(sourcePos.getMinBlockZ());
            b = biomeResolver.getNoiseBiome(quartX, 0, quartZ).value();
            if (carverBiomes.size() > 65536) {
                carverBiomes.clear();
            }
            carverBiomes.put(key, b);
        }
        return b;
    }

    // NoiseBasedChunkGenerator.applyCarvingMask
    private void applyCarvingMask(
        final ChunkAccess chunk,
        final CarvingMask mask,
        final RandomState randomState,
        final MaterialRule materialRule,
        final WorldGenerationContext context,
        final NoiseChunk noiseChunk,
        final java.util.function.Function<BlockPos, Holder<Biome>> biomeGetter,
        final CarvingMask.Filter filter
    ) {
        ChunkPos chunkPos = chunk.getPos();
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos helperPos = new BlockPos.MutableBlockPos();
        Aquifer aquifer = noiseChunk.aquifer();
        mask.visit(
            (x, z, bottomY, topY) -> {
                boolean hasGrass = false;
                int worldX = chunkPos.getBlockX(x);
                int worldZ = chunkPos.getBlockZ(z);

                for (int worldY = topY; worldY >= bottomY; worldY--) {
                    if (filter == null || filter.test(x, worldY, z)) {
                        blockPos.set(worldX, worldY, worldZ);
                        BlockState blockState = chunk.getBlockState(blockPos);
                        if (!blockState.is(BlockTags.UNCARVABLE)) {
                            if (blockState.is(Blocks.GRASS_BLOCK) || blockState.is(Blocks.MYCELIUM)) {
                                hasGrass = true;
                            }

                            BlockState state = aquifer.computeSubstance(worldX, worldY, worldZ, 0.0);
                            if (state != null) {
                                chunk.setBlockState(blockPos, state);
                                if (aquifer.shouldScheduleFluidUpdate() && !state.getFluidState().isEmpty()) {
                                    chunk.markPosForPostProcessing(blockPos);
                                }

                                if (hasGrass) {
                                    helperPos.setWithOffset(blockPos, Direction.DOWN);
                                    if (chunk.getBlockState(helperPos).is(Blocks.DIRT)) {
                                        randomState.surfaceSystem()
                                            .topMaterial(
                                                materialRule,
                                                randomState,
                                                context,
                                                biomeGetter,
                                                chunk,
                                                noiseChunk.cachingSamplers(),
                                                helperPos,
                                                !state.getFluidState().isEmpty()
                                            )
                                            .ifPresent(topMaterial -> {
                                                chunk.setBlockState(helperPos, topMaterial);
                                                if (!topMaterial.getFluidState().isEmpty()) {
                                                    chunk.markPosForPostProcessing(helperPos);
                                                }
                                            });
                                    }
                                }
                            }
                        }
                    }
                }
            }
        );
    }

    /** The chunk's noise biomes (made by doCreateBiomes once). */
    private Holder<Biome>[] biomesOf(int chunkX, int chunkZ) {
        long key = (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
        Holder<Biome>[] b = chunkBiomes.get(key);
        if (b == null) {
            ChunkAccess c = new ChunkAccess(new ChunkPos(chunkX, chunkZ), levelMinY, levelHeight);
            doCreateBiomes(c);
            b = c.biomes();
            if (chunkBiomes.size() > 16384) {
                chunkBiomes.clear();
            }
            chunkBiomes.put(key, b);
        }
        return b;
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
            BiomeManager biomeManager = new BiomeManager(regionBiomes(protoChunk), BiomeManager.obfuscateSeed(seed));
            WorldGenerationContext context = new WorldGenerationContext(this, protoChunk.getHeightAccessorForGeneration());
            randomState.surfaceSystem().buildSurface(randomState, biomeManager, context, protoChunk, noiseChunk, materialRule, possibleBiomes);
        }
    }

    /**
     * The noise biomes around a chunk as its region has them: the chunk's own, and its neighbours' quarts (BiomeManager
     * looks one quart out) made once each by the resolver, kept in an array (a quart ring 6×6 around, every height).
     */
    private BiomeResolver regionBiomes(final ChunkAccess chunk) {
        final int ownX = chunk.getPos().x();
        final int ownZ = chunk.getPos().z();
        @SuppressWarnings("unchecked")
        final Holder<Biome>[][] around = new Holder[9][];
        return (qx, qy, qz) -> {
            int cx = QuartPos.toSection(qx);
            int cz = QuartPos.toSection(qz);
            if (cx == ownX && cz == ownZ) {
                return chunk.getNoiseBiome(qx, qy, qz);
            }
            int dx = cx - ownX + 1;
            int dz = cz - ownZ + 1;
            if (dx < 0 || dx > 2 || dz < 0 || dz > 2) {
                return noiseBiome(qx, qy, qz);
            }
            Holder<Biome>[] b = around[dx * 3 + dz];
            if (b == null) {
                around[dx * 3 + dz] = b = biomesOf(cx, cz);
            }
            // ChunkAccess.getNoiseBiome over the neighbour's biomes
            int quartMinY = QuartPos.fromBlock(chunk.getMinY());
            int quartMaxY = quartMinY + QuartPos.fromBlock(chunk.getHeight()) - 1;
            int clampedQuartY = Math.max(quartMinY, Math.min(quartMaxY, qy));
            int sectionIndex = chunk.getSectionIndex(QuartPos.toBlock(clampedQuartY));
            return b[sectionIndex << 6 | (qx & 3) << 4 | (clampedQuartY & 3) << 2 | (qz & 3)];
        };
    }

    // ---- NoiseBasedChunkGenerator.getBaseHeight: a column from the noise alone (structures on the surface: villages) ----

    @Override
    public int getBaseHeight(final int x, final int z, final Heightmap.Types type, final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor,
        final RandomState randomState) {
        return this.iterateNoiseColumn(heightAccessor, randomState, x, z, null, type.isOpaque()).orElse(heightAccessor.getMinY());
    }

    // NoiseBasedChunkGenerator.getBaseColumn (ruined portals)
    @Override
    public com.futureold.worldgen.world.level.NoiseColumn getBaseColumn(final int x, final int z,
        final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor, final RandomState randomState) {
        com.futureold.worldgen.commons.MutableObject<com.futureold.worldgen.world.level.NoiseColumn> result =
            new com.futureold.worldgen.commons.MutableObject<>();
        this.iterateNoiseColumn(heightAccessor, randomState, x, z, result, null);
        return result.get();
    }

    // NoiseBasedChunkGenerator.iterateNoiseColumn
    private java.util.OptionalInt iterateNoiseColumn(final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor,
        final RandomState randomState, final int blockX, final int blockZ,
        final com.futureold.worldgen.commons.MutableObject<com.futureold.worldgen.world.level.NoiseColumn> columnReference,
        final java.util.function.Predicate<BlockState> tester) { // either may be null
        NoiseSettings noiseSettings = this.settings.noiseSettings().clampToHeightAccessor(heightAccessor);
        if (noiseSettings.height() <= 0) {
            return java.util.OptionalInt.empty();
        }

        DensityVolume volume = new DensityVolume(1, noiseSettings.height(), 1, blockX, noiseSettings.minY(), blockZ);
        BlockState[] writeTo;
        if (columnReference == null) {
            writeTo = null;
        } else {
            writeTo = new BlockState[volume.sizeY()];
            columnReference.setValue(new com.futureold.worldgen.world.level.NoiseColumn(volume.minBlockY(), writeTo));
        }

        try (NoiseChunk noiseChunk = new NoiseChunk(randomState, null, this.settings, this.globalFluidPicker, Blender.empty(), volume)) {
            Aquifer aquifer = noiseChunk.aquifer();
            BlockState defaultState = this.settings.defaultBlock();
            DensitySampler.Bound finalDensity = noiseChunk.cachingSamplers().get(this.settings.noiseRouter().finalDensity());

            try (ScopedDensityBuffer densityBuffer = finalDensity.sampleVolume(noiseChunk.volume())) {
                for (int y = volume.sizeY() - 1; y >= 0; y--) {
                    float density = densityBuffer.get(volume.indexUnchecked(0, y, 0));
                    int blockY = volume.blockY(y);
                    BlockState baseState = aquifer.computeSubstance(blockX, blockY, blockZ, density);
                    BlockState state = baseState == null ? defaultState : baseState;
                    if (writeTo != null) {
                        writeTo[y] = state;
                    }

                    if (tester != null && tester.test(state)) {
                        return java.util.OptionalInt.of(blockY + 1);
                    }
                }
            }
        }

        return java.util.OptionalInt.empty();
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
                            chunk.setBlockStateRaw(x, blockY, z, state);
                            oceanFloor.update(x, blockY, z, state);
                            worldSurface.update(x, blockY, z, state);
                            if (aquifer.shouldScheduleFluidUpdate() && !state.getFluidState().isEmpty()) {
                                blockPos.set(blockX, blockY, blockZ);
                                chunk.markPosForPostProcessing(blockPos);
                            }
                        }
                    }
                }
            }
        }
    }

    // ---- FEATURES: 26.3's ChunkGenerator.applyBiomeDecoration (structures: the ported ones, Structures26) ----

    private final com.google.common.base.Supplier<java.util.List<FeatureSorter.StepFeatureData>> featuresPerStep;

    /** The noise biome at quart coordinates outside any chunk of a region (26.3's uncached resolver). */
    public Holder<Biome> uncachedNoiseBiome(int quartX, int quartY, int quartZ) {
        return noiseBiome(quartX, quartY, quartZ);
    }

    public long seed() {
        return seed;
    }

    public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk) {
        StructureManager structureManager = structures.manager();
        ChunkPos centerPos = chunk.getPos();
        SectionPos sectionPos = SectionPos.of(centerPos, level.getMinSectionY());
        BlockPos origin = sectionPos.origin();
        java.util.List<FeatureSorter.StepFeatureData> featureList = this.featuresPerStep.get();
        WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.generateUniqueSeed()));
        long decorationSeed = random.setDecorationSeed(level.getSeed(), origin.getX(), origin.getZ());
        Set<Holder<Biome>> possibleBiomes = new java.util.HashSet<>();
        ChunkPos.rangeClosed(sectionPos.chunk(), 1).forEach(chunkPos -> {
            ChunkAccess chunkInRange = level.getChunk(chunkPos.x(), chunkPos.z());
            // 26.3: every section's biomes (LevelChunkSection.getBiomes().getAll)
            for (Holder<Biome> biome : chunkInRange.biomes()) {
                if (biome != null) {
                    possibleBiomes.add(biome);
                }
            }
        });
        possibleBiomes.retainAll(this.biomeSource.possibleBiomes());
        int featureStepCount = featureList.size();
        FeaturePlacer placer = new FeaturePlacer(level, this);
        int generationSteps = Math.max(GenerationStep.Decoration.values().length, featureStepCount);

        for (int stepIndex = 0; stepIndex < generationSteps; stepIndex++) {
            if (structureManager.shouldGenerateStructures()) {
                structures.placeStep(level, chunk, structureManager, random, decorationSeed, stepIndex);
            }

            if (stepIndex < featureStepCount) {
                java.util.Set<Integer> possibleFeaturesThisStep = new java.util.HashSet<>();

                for (Holder<Biome> biome : possibleBiomes) {
                    java.util.List<HolderSet<PlacedFeature>> featuresInBiome = this.getBiomeGenerationSettings(biome).features();
                    if (stepIndex < featuresInBiome.size()) {
                        HolderSet<PlacedFeature> featuresInBiomeThisStep = featuresInBiome.get(stepIndex);
                        FeatureSorter.StepFeatureData stepFeatureData = featureList.get(stepIndex);
                        featuresInBiomeThisStep.stream()
                            .map(Holder::value)
                            .forEach(feature -> possibleFeaturesThisStep.add(stepFeatureData.indexMapping().applyAsInt(feature)));
                    }
                }

                int[] indexArray = possibleFeaturesThisStep.stream().mapToInt(Integer::intValue).sorted().toArray();
                FeatureSorter.StepFeatureData stepFeatureData = featureList.get(stepIndex);

                for (int globalIndexOfFeature : indexArray) {
                    PlacedFeature feature = stepFeatureData.features().get(globalIndexOfFeature);
                    random.setFeatureSeed(decorationSeed, globalIndexOfFeature, stepIndex);
                    try {
                        placer.placeWithBiomeCheck(feature, random, origin);
                    } catch (RuntimeException e) {
                        // 26.3 crashes the game here; the port logs the feature it cannot place yet, once
                        FeatureErrors.report(feature, e);
                    }
                }
            }
        }
    }
}

