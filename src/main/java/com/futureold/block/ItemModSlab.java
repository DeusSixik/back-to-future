package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;

/** The item of a slab: vanilla's ItemSlab, which sets a slab on another into the double block. */
public class ItemModSlab extends ItemSlab {

    public ItemModSlab(Block block) {
        super(block, single(block), full(block), block == full(block));
    }

    private static BlockModSlab single(Block block) {
        BlockModSlab s = (BlockModSlab) block;
        return s.isOpaqueCube() ? s.other : s;
    }

    private static BlockModSlab full(Block block) {
        BlockModSlab s = (BlockModSlab) block;
        return s.isOpaqueCube() ? s : s.other;
    }

}
