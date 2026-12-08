package com.futureold.worldgen.world.entity;

/** Shim of 26.3's {@code EntitySpawnRequest}: the reason a mob is made, and whether it is made at once. */
public record EntitySpawnRequest(EntitySpawnReason reason, boolean shouldFinalize) {}
