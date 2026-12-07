package com.futureold.worldgen.world.level.levelgen.structure.pools;

/** Shim of 26.3's {@code StructureTemplatePool} until jigsaw structures are ported: its projections. */
public final class StructureTemplatePool {

    private StructureTemplatePool() {}

    public enum Projection {
        TERRAIN_MATCHING,
        RIGID
    }
}
