package com.futureold.worldgen.world.entity;

import com.futureold.worldgen.world.entity.animal.feline.Cat;
import com.futureold.worldgen.world.entity.monster.Witch;
import com.futureold.worldgen.world.entity.vehicle.minecart.MinecartChest;

/** Shim of 26.3's {@code EntityTypes}: the types generation names or makes (a line per type, its 26.3 id). */
public final class EntityTypes {

    public static final EntityType<?> SILVERFISH = EntityType.of("minecraft:silverfish");
    public static final EntityType<?> CAVE_SPIDER = EntityType.of("minecraft:cave_spider");
    public static final EntityType<?> SPIDER = EntityType.of("minecraft:spider");
    public static final EntityType<?> ZOMBIE = EntityType.of("minecraft:zombie");
    public static final EntityType<?> SKELETON = EntityType.of("minecraft:skeleton");
    public static final EntityType<?> BLAZE = EntityType.of("minecraft:blaze");
    public static final EntityType<Witch> WITCH = EntityType.of("minecraft:witch", Witch::new);
    public static final EntityType<Cat> CAT = EntityType.of("minecraft:cat", Cat::new);
    public static final EntityType<com.futureold.worldgen.world.entity.monster.ElderGuardian> ELDER_GUARDIAN = EntityType.of(
        "minecraft:elder_guardian", com.futureold.worldgen.world.entity.monster.ElderGuardian::new);
    public static final EntityType<com.futureold.worldgen.world.entity.monster.zombie.Drowned> DROWNED = EntityType.of(
        "minecraft:drowned", com.futureold.worldgen.world.entity.monster.zombie.Drowned::new);
    public static final EntityType<MinecartChest> CHEST_MINECART = EntityType.of("minecraft:chest_minecart", MinecartChest::new);
    public static final EntityType<com.futureold.worldgen.world.entity.boss.enderdragon.EndCrystal> END_CRYSTAL = EntityType.of(
        "minecraft:end_crystal", com.futureold.worldgen.world.entity.boss.enderdragon.EndCrystal::new);
    public static final EntityType<com.futureold.worldgen.world.entity.monster.illager.Evoker> EVOKER = EntityType.of(
        "minecraft:evoker", com.futureold.worldgen.world.entity.monster.illager.Evoker::new);
    public static final EntityType<com.futureold.worldgen.world.entity.monster.illager.Vindicator> VINDICATOR = EntityType.of(
        "minecraft:vindicator", com.futureold.worldgen.world.entity.monster.illager.Vindicator::new);
    public static final EntityType<com.futureold.worldgen.world.entity.animal.allay.Allay> ALLAY = EntityType.of(
        "minecraft:allay", com.futureold.worldgen.world.entity.animal.allay.Allay::new);

    public static final EntityType<com.futureold.worldgen.world.entity.monster.Shulker> SHULKER = EntityType.of(
        "minecraft:shulker", com.futureold.worldgen.world.entity.monster.Shulker::new);

    private EntityTypes() {}
}
