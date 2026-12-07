package com.futureold.worldgen.world.entity;

/** Shim of 26.3's {@code EntityType}: a mob's id (26.3's), what generation names a spawner's mob by. */
public final class EntityType<T> {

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

    @Override
    public String toString() {
        return this.id;
    }
}
