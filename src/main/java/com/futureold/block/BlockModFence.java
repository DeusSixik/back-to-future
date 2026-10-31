package com.futureold.block;

import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

/** Fences, with their own planks; how they join is {@link Fences} (for every fence, by a mixin). */
public class BlockModFence extends BlockFence {

    BlockModFence(Spec.BlockSpec spec, Material material) {
        super(FutureOld.MOD_ID + ":" + Variants.sprites(spec.variants.get(0))[0], material);
    }

}
