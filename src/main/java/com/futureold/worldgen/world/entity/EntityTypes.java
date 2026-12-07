package com.futureold.worldgen.world.entity;

/** Shim of 26.3's {@code EntityTypes}: the types generation names (a line per mob, its 26.3 id). */
public final class EntityTypes {

    public static final EntityType<?> SILVERFISH = EntityType.of("minecraft:silverfish");
    public static final EntityType<?> CAVE_SPIDER = EntityType.of("minecraft:cave_spider");
    public static final EntityType<?> SPIDER = EntityType.of("minecraft:spider");
    public static final EntityType<?> ZOMBIE = EntityType.of("minecraft:zombie");
    public static final EntityType<?> SKELETON = EntityType.of("minecraft:skeleton");
    public static final EntityType<?> BLAZE = EntityType.of("minecraft:blaze");

    private EntityTypes() {}
}
