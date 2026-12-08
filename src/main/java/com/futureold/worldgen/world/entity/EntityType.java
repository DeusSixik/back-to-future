package com.futureold.worldgen.world.entity;

import java.util.Optional;
import java.util.Set;

import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.world.level.ServerLevelAccessor;
import com.futureold.worldgen.world.level.storage.TagValueInput;

/**
 * Shim of 26.3's {@code EntityType}: a mob's id (26.3's), what generation names a spawner's mob by, and the entities of
 * a structure template ({@link #create}: their saved tags, which the game makes into its mobs).
 */
public final class EntityType<T> {

    /** 26.3's entities of a template that are not mobs (no finalizeSpawn). */
    private static final Set<String> NOT_MOBS = Set.of(
        "minecraft:armor_stand", "minecraft:item_frame", "minecraft:glow_item_frame", "minecraft:painting", "minecraft:item",
        "minecraft:minecart", "minecraft:chest_minecart", "minecraft:falling_block", "minecraft:end_crystal", "minecraft:leash_knot",
        "minecraft:marker", "minecraft:block_display", "minecraft:item_display", "minecraft:text_display", "minecraft:interaction",
        "minecraft:cushion"
    );

    private final String id;

    private EntityType(final String id) {
        this.id = id;
    }

    public static <T> EntityType<T> of(final String id) {
        return new EntityType<>(id);
    }

    /** 26.3's id, e.g. minecraft:silverfish. */
    public String id() {
        return this.id;
    }

    /** 26.3's EntityType.create(input, level, request): the entity of a saved tag (its "id"), or none without an id. */
    public static Optional<Entity> create(final TagValueInput input, final ServerLevelAccessor level, final EntitySpawnRequest request) {
        CompoundTag tag = input.tag();
        Optional<String> id = tag.getString("id");
        if (id.isEmpty()) {
            return Optional.empty();
        }
        EntityType<?> type = of(Identifier.parse(id.get()).toString());
        return Optional.of(NOT_MOBS.contains(type.id) ? new Entity(type, tag) : new Mob(type, tag));
    }

    @Override
    public String toString() {
        return this.id;
    }
}
