package com.futureold.worldgen.world.level.levelgen.structure.pools;

/** Shim of 26.3's {@code JigsawJunction} until jigsaw structures are ported: what Beardifier reads. */
public final class JigsawJunction {

    private final int sourceX;
    private final int sourceGroundY;
    private final int sourceZ;

    public JigsawJunction(final int sourceX, final int sourceGroundY, final int sourceZ) {
        this.sourceX = sourceX;
        this.sourceGroundY = sourceGroundY;
        this.sourceZ = sourceZ;
    }

    public int getSourceX() {
        return this.sourceX;
    }

    public int getSourceGroundY() {
        return this.sourceGroundY;
    }

    public int getSourceZ() {
        return this.sourceZ;
    }
}
