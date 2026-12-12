package com.futureold.worldgen.platform;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.init.Blocks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * What a 26.3 block state is in the game: a block and meta of 1.7.10, by the mod's table ({@link LegacyTable}) and the
 * blocks of the flattening it has not ({@link #special}). A state the mod has not is air, written to the log once.
 */
public final class LegacyStates {

    static {
        // as 26.3's Bootstrap: the registries (with Fluids and Blocks) before anything naming a block
        BuiltInRegistries.bootstrap();
    }

    private static final Logger LOG = LogManager.getLogger("futureold-worldgen");
    private static final Set<String> WARNED = new HashSet<>();
    public static final Legacy AIR = new Legacy(Blocks.air, 0);

    private LegacyStates() {}

    /** A block and meta of 1.7.10. */
    public static final class Legacy {

        public final net.minecraft.block.Block block;
        public final int meta;

        Legacy(net.minecraft.block.Block block, int meta) {
            this.block = block;
            this.meta = meta;
        }

        @Override
        public String toString() {
            return net.minecraft.block.Block.blockRegistry.getNameForObject(block) + ":" + meta;
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<BlockState, Legacy> CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    /** The 1.7.10 block of a 26.3 state (resolved once). */
    public static Legacy of(BlockState state) {
        Legacy l = CACHE.get(state);
        if (l == null) {
            l = resolve(state);
            CACHE.putIfAbsent(state, l);
        }
        return l;
    }

    private static Legacy resolve(BlockState state) {
        LegacyTable.Match match = LegacyTable.match(state);
        if (match == null) {
            Map<String, String> values = new HashMap<>();
            state.getValues().forEach(v -> values.put(v.property().getName(), v.valueName()));
            Legacy special = special(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), values);
            if (special != null) {
                return special;
            }
        }
        net.minecraft.block.Block block = match == null ? null
            : (net.minecraft.block.Block) net.minecraft.block.Block.blockRegistry.getObject(match.registryName);
        if (block == null || block == Blocks.air && !state.isAir()) {
            synchronized (WARNED) {
                if (WARNED.add(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) {
                    LOG.warn("26.3 block {} is not in the mod: generated as air", state);
                }
            }
            return AIR;
        }
        return new Legacy(block, match.meta);
    }

    /**
     * The plants of a potted 26.3 block that 1.7.10's flower pot holds, by meta - 1 (the pot's meta: its tile entity gets
     * the plant when made, BlockEntities26). 1.12's table has no potted blocks (1.12 kept the plant in the tile entity).
     */
    private static final String[][] POTTED = { { "poppy", "red_flower", "0" }, { "dandelion", "yellow_flower", "0" },
        { "oak_sapling", "sapling", "0" }, { "spruce_sapling", "sapling", "1" }, { "birch_sapling", "sapling", "2" },
        { "jungle_sapling", "sapling", "3" }, { "acacia_sapling", "sapling", "4" }, { "dark_oak_sapling", "sapling", "5" },
        { "red_mushroom", "red_mushroom", "0" }, { "brown_mushroom", "brown_mushroom", "0" }, { "cactus", "cactus", "0" },
        { "dead_bush", "deadbush", "0" }, { "fern", "tallgrass", "2" }, { "blue_orchid", "red_flower", "1" },
        { "allium", "red_flower", "2" }, { "azure_bluet", "red_flower", "3" }, { "red_tulip", "red_flower", "4" },
        { "orange_tulip", "red_flower", "5" }, { "white_tulip", "red_flower", "6" }, { "pink_tulip", "red_flower", "7" },
        { "oxeye_daisy", "red_flower", "8" } };

    /** The plant (an item and its damage) of a flower pot's meta from {@link #POTTED}, or null. */
    public static net.minecraft.item.ItemStack pottedPlant(int meta) {
        if (meta < 1 || meta > POTTED.length) {
            return null;
        }
        String[] p = POTTED[meta - 1];
        net.minecraft.item.Item item = (net.minecraft.item.Item) net.minecraft.item.Item.itemRegistry.getObject("minecraft:" + p[1]);
        return item == null ? null : new net.minecraft.item.ItemStack(item, 1, Integer.parseInt(p[2]));
    }

    /**
     * The 26.3 blocks of the flattening that 1.12's table has not: a potted plant (a flower pot, the plant by meta), the
     * empty flower pot, a water cauldron (1.7.10's cauldron keeps its level in meta) and the pumpkin without a face (1.7.10's meta 4: no side
     * is its face; 1.12's pumpkin is 26.3's carved one), a stem attached to its fruit (1.7.10's ripe stem).
     */
    private static Legacy special(String id, Map<String, String> values) {
        if (id.startsWith("minecraft:potted_")) {
            String plant = id.substring("minecraft:potted_".length());
            for (int i = 0; i < POTTED.length; i++) {
                if (POTTED[i][0].equals(plant)) {
                    return new Legacy(Blocks.flower_pot, i + 1);
                }
            }
            return new Legacy(Blocks.flower_pot, 0);
        }
        if (id.equals("minecraft:flower_pot")) {
            // the empty pot: the table names its rows by their plants (potted_cactus...)
            return new Legacy(Blocks.flower_pot, 0);
        }
        if (id.equals("minecraft:water_cauldron")) {
            String level = values.get("level");
            return new Legacy(Blocks.cauldron, level == null ? 3 : Integer.parseInt(level));
        }
        if (id.equals("minecraft:pumpkin")) {
            return new Legacy(Blocks.pumpkin, 4);
        }
        if (id.equals("minecraft:attached_melon_stem") || id.equals("minecraft:attached_pumpkin_stem")) {
            // a stem by its fruit (a woodland mansion's garden): 1.7.10's ripe stem (age 7) bends to the fruit beside it
            return new Legacy(id.contains("melon") ? Blocks.melon_stem : Blocks.pumpkin_stem, 7);
        }
        return null;
    }

    // ---- backwards: a 1.7.10 block and meta as a 26.3 state (what /place reads of a loaded world: LiveLevel26) ----

    private static final Map<net.minecraft.block.Block, BlockState[]> STATES = new java.util.IdentityHashMap<>();

    /**
     * The 26.3 state of a 1.7.10 block and meta ({@link LegacyTable#back}); air for air, null when the table has no row
     * (another mod's block, a meta the block does not use).
     */
    public static @Nullable BlockState state(net.minecraft.block.Block block, int meta) {
        if (block == Blocks.air) {
            return com.futureold.worldgen.world.level.block.Blocks.AIR.defaultBlockState();
        }
        BlockState[] byMeta;
        synchronized (STATES) {
            byMeta = STATES.get(block);
            if (byMeta == null) {
                byMeta = statesOf(block);
                STATES.put(block, byMeta);
            }
        }
        return byMeta[meta & 15];
    }

    private static BlockState[] statesOf(net.minecraft.block.Block block) {
        BlockState[] out = new BlockState[16];
        Object name = net.minecraft.block.Block.blockRegistry.getNameForObject(block);
        if (name != null) {
            for (int meta = 0; meta < 16; meta++) {
                out[meta] = LegacyTable.back(name.toString(), meta);
            }
        }
        return out;
    }
}
