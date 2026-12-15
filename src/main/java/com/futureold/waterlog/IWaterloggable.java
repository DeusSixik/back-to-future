package com.futureold.waterlog;

import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

/**
 * Implemented by a {@link net.minecraft.block.Block} that decides itself whether it can hold a fluid. It overrides
 * the config lists and the code registrations for that block.
 */
public interface IWaterloggable {

    /**
     * Whether the block at (x, y, z) with this metadata can hold the fluid. {@code world} is null when the question is
     * asked without a position (for example by {@link Waterlog#canWaterlog(net.minecraft.block.Block, int)}).
     */
    boolean canBeWaterlogged(World world, int x, int y, int z, int meta, Fluid fluid);
}
