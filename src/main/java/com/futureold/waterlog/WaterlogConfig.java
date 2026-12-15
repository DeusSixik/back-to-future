package com.futureold.waterlog;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraftforge.common.config.Configuration;

/** The section waterlogging of config/futureold.cfg. */
public final class WaterlogConfig {

    private static final String SECTION = "waterlogging";

    /** Reverworld 2's blocks: 26.3's waterloggable ones, pointed dripstone and sulfur spikes (not icicles). */
    private static final String[] DEFAULT_BLOCKS = { "reverworld:azalea_leaves", "reverworld:flowering_azalea_leaves",
        "reverworld:hanging_roots", "reverworld:glow_lichen", "reverworld:small_amethyst_bud",
        "reverworld:medium_amethyst_bud", "reverworld:large_amethyst_bud", "reverworld:amethyst_cluster",
        "reverworld:pointed_dripstone", "reverworld:sulfur_spike" };

    static List<String> blocks = Arrays.asList(DEFAULT_BLOCKS);
    static List<String> excludedBlocks = Collections.emptyList();
    static List<String> fluids = Collections.singletonList("water");
    static List<String> faceOverrides = Collections.emptyList();
    static boolean bucket = true;
    static boolean spread = true;
    static boolean spreadEveryTick;

    private WaterlogConfig() {}

    public static void load(Configuration c) {
        blocks = Arrays.asList(
            c.getStringList(
                "waterloggableBlocks",
                SECTION,
                DEFAULT_BLOCKS,
                "More blocks that can hold water, besides the kinds the mod knows by itself (slabs, stairs, fences, doors, beds, chests, rails, leaves, pistons and so on, vanilla's, its own and other mods' made from them): modid:name (any metadata) or modid:name:meta (0..15 or *); * in modid and name matches any characters. Lines starting with # are ignored."));
        excludedBlocks = Arrays.asList(
            c.getStringList(
                "excludedBlocks",
                SECTION,
                new String[0],
                "Blocks that never hold water, in the same format; wins over the kinds the mod knows and over waterloggableBlocks."));
        fluids = Arrays.asList(
            c.getStringList(
                "fluids",
                SECTION,
                new String[] { "water" },
                "Fluids that blocks can hold, by Forge fluid name: vanilla water and Forge BlockFluidClassic fluids. Lava is never allowed."));
        bucket = c.getBoolean(
            "bucket",
            SECTION,
            true,
            "Buckets: a filled bucket waterlogs the block it is used on (sneak: places the fluid beside it), an empty bucket takes the fluid out of a waterlogged block. Dispensers too.");
        spread = c.getBoolean(
            "spread",
            SECTION,
            true,
            "The fluid flows out of the open (not fully covered) faces of waterlogged blocks.");
        spreadEveryTick = c.getBoolean(
            "spreadEveryTick",
            SECTION,
            false,
            "Flow out of waterlogged blocks on the next tick instead of after the tick rate of the fluid (water: 5 ticks).");
        faceOverrides = Arrays.asList(
            c.getStringList(
                "faceOverrides",
                SECTION,
                new String[0],
                "Faces the fluid passes, for blocks whose collision boxes give the wrong answer: modid:name[:meta]=faces, faces are letters of d (down), u (up), n, s, w, e, or all, or none; for example minecraft:hopper=u. Without an entry a face is open unless the collision boxes of the block cover it completely."));
    }
}
