package com.futureold.block;

import net.minecraft.block.material.Material;

import com.futureold.content.Spec;

/**
 * 26.3's lodestone (Blocks.LODESTONE): a plain block, strength 3.5, its own sound type, mined with a pickaxe, that
 * pistons never move (PushReaction.IMMOVEABLE). A compass used on it points to it (item/Compasses).
 */
public class BlockLodestone extends BlockCube {

    BlockLodestone(Spec.BlockSpec spec, Material material) {
        super(spec, material);
    }

    @Override
    public int getMobilityFlag() {
        return 2;
    }
}
