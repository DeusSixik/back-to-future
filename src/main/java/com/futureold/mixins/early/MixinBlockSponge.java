package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSponge;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

import com.futureold.block.Sponge;

/** Vanilla's sponge (which does nothing in 1.7.10) soaks up water as 26.3's (Sponge). */
@Mixin(BlockSponge.class)
public abstract class MixinBlockSponge extends Block {

    protected MixinBlockSponge(Material material) {
        super(material);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        Sponge.tryAbsorb(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        Sponge.tryAbsorb(world, x, y, z);
    }
}
