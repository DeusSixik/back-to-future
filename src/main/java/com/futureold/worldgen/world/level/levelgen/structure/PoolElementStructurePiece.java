package com.futureold.worldgen.world.level.levelgen.structure;

import java.util.List;

import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePieceType;
import com.futureold.worldgen.world.level.levelgen.structure.pools.JigsawJunction;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructurePoolElement;

/**
 * Shim of 26.3's {@code PoolElementStructurePiece} (a jigsaw structure's piece) until jigsaw structures are ported:
 * the members Beardifier reads. No piece of this type is made yet.
 */
public abstract class PoolElementStructurePiece extends StructurePiece {

    protected PoolElementStructurePiece(final StructurePieceType type, final int genDepth, final BoundingBox boundingBox) {
        super(type, genDepth, boundingBox);
    }

    public abstract StructurePoolElement getElement();

    public abstract int getGroundLevelDelta();

    public abstract List<JigsawJunction> getJunctions();
}
