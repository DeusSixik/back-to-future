package com.futureold.worldgen.world.level.block.state;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.platform.LegacyStates;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Shim of 26.3's {@code BlockState}: a 26.3 block with property values (as their names), one instance for each. The
 * block and meta of 1.7.10 it is placed as ({@link #legacy()}) come from the mod's table and are kept here.
 */
public final class BlockState {

    private static final Map<Block, Map<ImmutableMap<String, String>, BlockState>> STATES = new ConcurrentHashMap<>();

    /** {"Name": id, "Properties": {name: value}}, as 26.3's. */
    public static final Codec<BlockState> CODEC = BlockState::decode;

    private final Block block;
    private final ImmutableMap<String, String> properties;
    private final boolean air;
    private final FluidState fluid;
    private volatile LegacyStates.Legacy legacy;

    private BlockState(Block block, ImmutableMap<String, String> properties) {
        this.block = block;
        this.properties = properties;
        String path = block.id().getPath();
        this.air = path.equals("air") || path.equals("cave_air") || path.equals("void_air");
        this.fluid = Fluids.stateOf(path, properties);
    }

    public static BlockState of(Block block, ImmutableMap<String, String> properties) {
        return STATES.computeIfAbsent(block, b -> new ConcurrentHashMap<>())
            .computeIfAbsent(properties, p -> new BlockState(block, p));
    }

    private static DataResult<BlockState> decode(JsonElement in) {
        // 26.3: a block id alone is its default state
        if (in != null && in.isJsonPrimitive() && in.getAsJsonPrimitive().isString()) {
            return DataResult.success(Block.byName(Identifier.parse(in.getAsString())).defaultBlockState());
        }
        if (in == null || !in.isJsonObject()) {
            return DataResult.error(() -> "Not a block state: " + in);
        }
        JsonObject o = in.getAsJsonObject();
        if (!o.has("Name")) {
            return DataResult.error(() -> "No Name in block state " + in);
        }
        Block block = Block.byName(Identifier.parse(o.get("Name").getAsString()));
        if (!o.has("Properties")) {
            return DataResult.success(block.defaultBlockState());
        }
        ImmutableMap.Builder<String, String> props = ImmutableMap.builder();
        for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("Properties").entrySet()) {
            props.put(e.getKey(), e.getValue().getAsString());
        }
        return DataResult.success(of(block, props.build()));
    }

    public Block getBlock() {
        return block;
    }

    public Holder<Block> getBlockHolder() {
        return block.builtInRegistryHolder();
    }

    public boolean is(Block block) {
        return this.block == block;
    }

    public boolean is(TagKey<Block> tag) {
        return block.isIn(tag);
    }

    public boolean is(HolderSet<Block> blocks) {
        for (Holder<Block> h : blocks) {
            if (h.value() == block) {
                return true;
            }
        }
        return false;
    }

    public boolean is(Holder<Block> block) {
        return block.value() == this.block;
    }

    public boolean isAir() {
        return air;
    }

    public FluidState getFluidState() {
        return fluid;
    }

    /** The value of a property by its name, if the state has it. */
    public Optional<String> getValue(String property) {
        return Optional.ofNullable(properties.get(property));
    }

    public ImmutableMap<String, String> properties() {
        return properties;
    }

    /** The same block with the property set. */
    public BlockState with(String property, String value) {
        ImmutableMap.Builder<String, String> b = ImmutableMap.builder();
        properties.forEach((k, v) -> {
            if (!k.equals(property)) {
                b.put(k, v);
            }
        });
        b.put(property, value);
        return of(block, b.build());
    }

    /** The block and meta of 1.7.10 this state is placed as. */
    public LegacyStates.Legacy legacy() {
        LegacyStates.Legacy l = legacy;
        if (l == null) {
            legacy = l = LegacyStates.resolve(this);
        }
        return l;
    }

    @Override
    public String toString() {
        return block.id() + (properties.isEmpty() ? "" : properties.toString());
    }
}
