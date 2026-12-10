package com.futureold.worldgen.world.entity;

import com.futureold.worldgen.world.entity.vehicle.minecart.MinecartChest;

/** Shim of 26.3's {@code EntityTypes}: the types generation names or makes (a line per type, its 26.3 id). */
public final class EntityTypes {

    public static final EntityType<?> SILVERFISH = EntityType.of("minecraft:silverfish");
    public static final EntityType<?> CAVE_SPIDER = EntityType.of("minecraft:cave_spider");
    public static final EntityType<?> SPIDER = EntityType.of("minecraft:spider");
    public static final EntityType<?> ZOMBIE = EntityType.of("minecraft:zombie");
    public static final EntityType<?> SKELETON = EntityType.of("minecraft:skeleton");
    public static final EntityType<?> BLAZE = EntityType.of("minecraft:blaze");
    public static final EntityType<MinecartChest> CHEST_MINECART = EntityType.of("minecraft:chest_minecart", MinecartChest::new);

    private EntityTypes() {}
}
