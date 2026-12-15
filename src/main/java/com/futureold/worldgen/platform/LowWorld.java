package com.futureold.worldgen.platform;

import java.util.Optional;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.pools.DimensionPadding;

/**
 * The overworld of 26.4 in a world of 0…255 (the world type "normal_26_3", without ExtendedHeight): the land from y 32
 * up is 26.4's, the layers −59…32 lie in 5…32, the bedrock −64…−59 in 0…5. The density functions and material rules of
 * it are data (futureold:low/…, made by tools/worldgen/low.py of 26.4's, the same heights); what 26.4 picks a height
 * for in code — ores and other features, carvers, jigsaw structures — is picked in 26.4's heights and laid here.
 */
public final class LowWorld {

    /** The noise settings: data/futureold/worldgen/noise_settings/low/overworld.json. */
    public static final String SETTINGS = "futureold:low/overworld";
    public static final int MIN_Y = 0, HEIGHT = 256;
    /** 26.4's overworld heights: the anchors (above_bottom, below_top) of features and carvers are by them. */
    private static final int MIN_Y_26 = -64, HEIGHT_26 = 384;
    /** Under this the layers lie closer; the top of the bedrock in 26.4 and here (low.py's POINTS). */
    private static final int SAME = 32, BEDROCK_26 = -59, BEDROCK = 5;

    /** 26.4's fluid picker fills caves with lava below -54. */
    static final int LAVA_LEVEL = y(-54);
    /**
     * Aquifer.computeFluidType: an aquifer's fluid is lava in places at -10 and lower. Lower here than y(-10): the aquifers'
     * levels go by cells of 40 blocks, one under 32 here for 26.4's three (as much lava a chunk as 26.4's).
     */
    static final int LAVA_AQUIFERS = 14;

    /** Structures under the ground end here: the sea's floor is mostly higher. */
    private static final int STRUCTURES_TOP = 50;

    private LowWorld() {}

    /** A height of 26.4's overworld in the low one (under the bottom stays under it). */
    public static int y(int y26) {
        if (y26 >= SAME) {
            return y26;
        }
        if (y26 <= BEDROCK_26) {
            return y26 - MIN_Y_26;
        }
        return BEDROCK + Math.round((y26 - BEDROCK_26) * (float) (SAME - BEDROCK) / (SAME - BEDROCK_26));
    }

    /** VerticalAnchor.Context of what is picked in 26.4's heights: its y() lays them here. */
    public static VerticalAnchor.Context anchors(int seaLevel) {
        return new VerticalAnchor.Context(MIN_Y_26, HEIGHT_26, seaLevel, true);
    }

    /**
     * The start height of a jigsaw structure under the ground (no heightmap: an ancient city, trial chambers). Their
     * sizes are 26.4's, so it is not the start that is laid closer to the bottom but the space under the structure:
     * an ancient city's lowest blocks (-52) are at 5, trial chambers start at 17…37.
     */
    public static int structureStart(VerticalAnchor.Context anchors, int y26) {
        return anchors.low() ? y26 + 57 : y26;
    }

    /** Trial chambers (the structure with a padding) grow between the bedrock and the land, not through it. */
    public static DimensionPadding padding(VerticalAnchor.Context anchors, DimensionPadding padding) {
        return !anchors.low() || padding == DimensionPadding.ZERO ? padding
            : new DimensionPadding(BEDROCK, HEIGHT - STRUCTURES_TOP);
    }

    /** The structure's biome is looked for at the depth of its start in 26.4 (an ancient city's: the deep dark). */
    public static Optional<Structure.GenerationStub> biomeAtDepth(VerticalAnchor.Context anchors, int y26, Optional<Structure.GenerationStub> stub) {
        return !anchors.low() || stub.isEmpty() ? stub
            : Optional.of(new Structure.GenerationStub(new BlockPos(stub.get().position().getX(), y(y26), stub.get().position().getZ()),
                stub.get().generator()));
    }
}
