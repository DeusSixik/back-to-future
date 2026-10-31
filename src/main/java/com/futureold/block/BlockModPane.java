package com.futureold.block;

import java.util.Random;

import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

/** Bars (copper): vanilla's panes with their sprites (bars, edge). */
public class BlockModPane extends BlockPane {

    BlockModPane(Spec.BlockSpec spec, Material material) {
        super(
            FutureOld.MOD_ID + ":" + Variants.sprites(spec.variants.get(0))[0],
            FutureOld.MOD_ID + ":" + Variants.sprites(spec.variants.get(0))[1],
            material,
            true);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        Copper.randomTick(world, x, y, z, random);
    }

}
