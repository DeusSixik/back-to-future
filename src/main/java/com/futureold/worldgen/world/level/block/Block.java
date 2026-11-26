package com.futureold.worldgen.world.level.block;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.google.common.collect.ImmutableMap;

/**
 * Shim of 26.3's {@code Block}: a 26.3 block id. What it is in the game (block and meta of 1.7.10) is the mod's table
 * ({@link com.futureold.worldgen.platform.LegacyStates}); its tags are 26.3's tag files.
 */
public class Block {

    private static final Map<Identifier, Block> BY_ID = new ConcurrentHashMap<>();
    private static final Map<TagKey<Block>, Set<Block>> TAGS = new ConcurrentHashMap<>();

    private final Identifier id;
    private final BlockState defaultState;

    private Block(Identifier id) {
        this.id = id;
        this.defaultState = BlockState.of(this, ImmutableMap.of());
    }

    public static Block byName(String name) {
        return byName(Identifier.withDefaultNamespace(name));
    }

    public static Block byName(Identifier id) {
        return BY_ID.computeIfAbsent(id, Block::new);
    }

    public Identifier id() {
        return id;
    }

    public BlockState defaultBlockState() {
        return defaultState;
    }

    public Holder<Block> builtInRegistryHolder() {
        return BuiltInRegistries.BLOCK.get(id).get();
    }

    /** In the 26.3 block tag (its file, other tags in it resolved). */
    /** This block's answers by tag (tags are interned: identity keys), copied on write. */
    private volatile Map<TagKey<Block>, Boolean> inTags = new java.util.IdentityHashMap<>();

    public boolean isIn(TagKey<Block> tag) {
        Boolean known = inTags.get(tag);
        if (known != null) {
            return known;
        }
        boolean in = tagMembers(tag).contains(this);
        synchronized (this) {
            Map<TagKey<Block>, Boolean> copy = new java.util.IdentityHashMap<>(inTags);
            copy.put(tag, in);
            inTags = copy;
        }
        return in;
    }

    private static Set<Block> tagMembers(TagKey<Block> tag) {
        return TAGS.computeIfAbsent(tag, t -> {
            Set<Block> set = new HashSet<>();
            for (Holder<Block> h : BuiltInRegistries.BLOCK.getOrCreateTag(t)) {
                set.add(h.value());
            }
            return Collections.unmodifiableSet(set);
        });
    }

    @Override
    public String toString() {
        return "Block{" + id + "}";
    }
}
