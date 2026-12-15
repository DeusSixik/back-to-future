package com.futureold.mixins.early.waterlog;

import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The private flow helpers of the vanilla liquid, for the fluid flowing out of waterlogged blocks. */
@Mixin(BlockDynamicLiquid.class)
public interface BlockDynamicLiquidInvoker {

    /** Whether the liquid can flow into the cell (not the same liquid, not lava, not blocked). */
    @Invoker("func_149809_q")
    boolean futureold$wlCanFlowInto(World world, int x, int y, int z);

    /** Flows into the cell with this level (8 and more: falling), breaking what is there. */
    @Invoker("func_149813_h")
    void futureold$wlFlowInto(World world, int x, int y, int z, int level);

    /** Whether the cell blocks the flow (doors, signs, ladders, reeds, solid materials, waterlogged blocks). */
    @Invoker("func_149807_p")
    boolean futureold$wlBlocksFlow(World world, int x, int y, int z);

    /** The distance to the nearest drop from the cell, up to 4; {@code from}: the direction it was entered by. */
    @Invoker("func_149812_c")
    int futureold$wlFlowCost(World world, int x, int y, int z, int depth, int from);
}
