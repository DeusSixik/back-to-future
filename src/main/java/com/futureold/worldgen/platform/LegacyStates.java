package com.futureold.worldgen.platform;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.init.Blocks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * What a 26.3 block state is in the game: a block and meta of 1.7.10. The table is the mod's own: debug_stick.json
 * (vanilla blocks by 26.3's DataFixer table, and the mod's blocks that keep a state in meta: each meta with its 26.3 id
 * and properties) and blocks.json (the mod's other blocks: their 26.3 ids by meta). Of the rows with the state's id,
 * the one whose properties all agree with the state's and that has most of them wins (the lowest meta of equals); a
 * still liquid before a flowing one. A state the mod has not is air, written to the log once.
 */
public final class LegacyStates {

    static {
        // as 26.3's Bootstrap: the registries (with Fluids and Blocks) before anything naming a block
        com.futureold.worldgen.core.registries.BuiltInRegistries.bootstrap();
    }

    private static final Logger LOG = LogManager.getLogger("futureold-worldgen");
    private static final Map<String, List<Row>> ROWS = load();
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

    private static final class Row {

        final String registryName;
        final int meta;
        final Map<String, String> properties;

        Row(String registryName, int meta, Map<String, String> properties) {
            this.registryName = registryName;
            this.meta = meta;
            this.properties = properties;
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
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        Map<String, String> values = new HashMap<>();
        state.getValues().forEach(v -> values.put(v.property().getName(), v.valueName()));
        List<Row> rows = ROWS.get(id);
        Row best = null;
        int bestScore = -1;
        if (rows != null) {
            for (Row r : rows) {
                int score = 0;
                boolean agrees = true;
                for (Map.Entry<String, String> p : r.properties.entrySet()) {
                    String v = values.get(p.getKey());
                    if (v == null) {
                        continue;
                    }
                    if (!v.equals(p.getValue())) {
                        agrees = false;
                        break;
                    }
                    score++;
                }
                // a still liquid (minecraft:water) before a flowing one (minecraft:flowing_water)
                if (agrees && !r.registryName.startsWith("minecraft:flowing_")) {
                    score += 1000;
                }
                if (agrees && (score > bestScore || score == bestScore && r.meta < best.meta)) {
                    best = r;
                    bestScore = score;
                }
            }
        }
        if (best == null) {
            Legacy special = special(id, values);
            if (special != null) {
                return special;
            }
        }
        String registryName = best == null ? null : multifaceId(best.registryName, values);
        net.minecraft.block.Block block = best == null ? null
            : (net.minecraft.block.Block) net.minecraft.block.Block.blockRegistry.getObject(registryName);
        if (block == null || block == Blocks.air && !state.isAir()) {
            synchronized (WARNED) {
                if (WARNED.add(id)) {
                    LOG.warn("26.3 block {} is not in the mod: generated as air", state);
                }
            }
            return AIR;
        }
        if (block == Blocks.double_plant && "upper".equals(values.get("half"))) {
            // 1.7.10's upper half is meta 8 of every kind (the table has only the lower halves: the kind is theirs)
            return new Legacy(block, 8);
        }
        return new Legacy(block, best.meta);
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
     * The 26.3 blocks of the flattening that 1.12's table has not: a potted plant (a flower pot, the plant by meta), a
     * water cauldron (1.7.10's cauldron keeps its level in meta) and the pumpkin without a face (1.7.10's meta 4: no side
     * is its face; 1.12's pumpkin is 26.3's carved one).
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
        if (id.equals("minecraft:water_cauldron")) {
            String level = values.get("level");
            return new Legacy(Blocks.cauldron, level == null ? 3 : Integer.parseInt(level));
        }
        if (id.equals("minecraft:pumpkin")) {
            return new Legacy(Blocks.pumpkin, 4);
        }
        return null;
    }

    /**
     * The mod's faces on blocks (glow lichen, sculk vein, resin clump: BlockGlowLichen) keep down, up, north and south
     * in the meta and west and east in the id: id k (the first, then _1, _2, _3) holds west for bit 0 and east for
     * bit 1. The table has no west and east (the debug stick cannot change the id), so the id is the state's.
     */
    private static String multifaceId(String registryName, Map<String, String> values) {
        if (!registryName.startsWith("futureold:") || !values.containsKey("west") || !values.containsKey("east")) {
            return registryName;
        }
        String base = registryName.replaceFirst("_[123]$", "");
        if (!ROWS_BY_REGISTRY.contains(base + "_1")) {
            return registryName;
        }
        int k = ("true".equals(values.get("west")) ? 1 : 0) | ("true".equals(values.get("east")) ? 2 : 0);
        return k == 0 ? base : base + "_" + k;
    }

    /** The registry names the table has. */
    private static final Set<String> ROWS_BY_REGISTRY = registries();

    private static Set<String> registries() {
        Set<String> out = new HashSet<>();
        for (List<Row> rows : ROWS.values()) {
            for (Row r : rows) {
                out.add(r.registryName);
            }
        }
        return out;
    }

    private static Map<String, List<Row>> load() {
        Map<String, List<Row>> rows = new HashMap<>();
        JsonObject debug = json("/assets/futureold/debug_stick.json").getAsJsonObject();
        JsonArray layouts = debug.getAsJsonArray("layouts");
        for (Map.Entry<String, JsonElement> e : debug.getAsJsonObject("blocks").entrySet()) {
            JsonArray block = e.getValue().getAsJsonArray();
            JsonObject layout = layouts.get(block.get(0).getAsInt()).getAsJsonObject();
            JsonArray names = block.get(1).getAsJsonArray();
            JsonArray slots = layout.getAsJsonArray("slots");
            for (JsonElement rowJson : layout.getAsJsonArray("rows")) {
                JsonArray row = rowJson.getAsJsonArray();
                int meta = row.get(0).getAsInt();
                int slot = row.get(1).getAsInt();
                JsonArray props = slots.get(slot).getAsJsonArray();
                Map<String, String> p = new HashMap<>();
                for (int i = 0; i < props.size(); i++) {
                    JsonArray prop = props.get(i).getAsJsonArray();
                    p.put(prop.get(0).getAsString(), prop.get(1).getAsJsonArray().get(row.get(2 + i).getAsInt()).getAsString());
                }
                add(rows, "minecraft:" + names.get(slot).getAsString(), new Row(e.getKey(), meta, p));
            }
        }
        for (JsonElement b : json("/assets/futureold/blocks.json").getAsJsonObject().getAsJsonArray("blocks")) {
            JsonObject block = b.getAsJsonObject();
            String registry = "futureold:" + block.get("name").getAsString();
            if (debug.getAsJsonObject("blocks").has(registry)) {
                continue;
            }
            for (JsonElement v : block.getAsJsonArray("variants")) {
                JsonObject variant = v.getAsJsonObject();
                add(rows, "minecraft:" + variant.get("id").getAsString(),
                    new Row(registry, variant.get("meta").getAsInt(), new HashMap<>()));
            }
        }
        dropUnkept(rows);
        return rows;
    }

    /**
     * A property that every row of a block (of one half, for a two-block one) has with the same value is not kept in
     * 1.7.10's meta: the table only fills it in (1.12's upper door half is facing=east, open=false whatever the lower
     * one, which keeps them; the lower one is hinge=right, powered=false, which the upper keeps). It is not compared:
     * a state with another value is the same block, not air (a door's upper half facing north was air, and its lower
     * half, alone, invisible, broke into an item at the first signal).
     */
    private static void dropUnkept(Map<String, List<Row>> rows) {
        for (List<Row> block : rows.values()) {
            Map<String, List<Row>> byHalf = new HashMap<>();
            for (Row r : block) {
                byHalf.computeIfAbsent(String.valueOf(r.properties.get("half")), k -> new ArrayList<>()).add(r);
            }
            for (List<Row> group : byHalf.values()) {
                Set<String> constant = new HashSet<>(group.get(0).properties.keySet());
                constant.remove("half");
                for (Row r : group) {
                    constant.removeIf(k -> !group.get(0).properties.get(k).equals(r.properties.get(k)));
                }
                for (Row r : group) {
                    r.properties.keySet().removeAll(constant);
                }
            }
        }
    }

    private static void add(Map<String, List<Row>> rows, String id, Row row) {
        rows.computeIfAbsent(id, k -> new ArrayList<>()).add(row);
    }

    private static JsonElement json(String path) {
        try (InputStream in = LegacyStates.class.getResourceAsStream(path);
            Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }
}
