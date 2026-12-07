package com.futureold.worldgen.world.level.levelgen.structure.pools;

/** Shim of 26.3's {@code StructurePoolElement} until jigsaw structures are ported: what Beardifier reads. */
public abstract class StructurePoolElement {

    public abstract StructureTemplatePool.Projection getProjection();
}
