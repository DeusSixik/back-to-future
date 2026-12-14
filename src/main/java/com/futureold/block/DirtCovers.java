package com.futureold.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.futureold.worldgen.platform.LegacyStates;
import com.futureold.worldgen.world.level.block.FenceGateBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * 26.3's PathBlock and FarmlandBlock: they turn to dirt under a block that {@code isSolid} (BlockState.isSolid:
 * forceSolidOn/Off, else a collision box big enough — slabs, fences, chests, signs and banners yes; torches, carpets,
 * snow layers, flower pots, repeaters no); the path stays under a fence gate.
 */
public final class DirtCovers {

    private DirtCovers() {}

    /**
     * BlockState.isSolid of the block at x, y, z by its 26.3 state; another mod's block (no 26.3 state) by its 1.7.10
     * material, as 1.7.10's farmland asked.
     */
    public static boolean isSolid(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        BlockState state = LegacyStates.state(block, world.getBlockMetadata(x, y, z));
        return state != null ? state.isSolid() : block.getMaterial()
            .isSolid();
    }

    /** PathBlock.canSurvive: nothing solid over it, or a fence gate. */
    public static boolean pathSurvives(World world, int x, int y, int z) {
        if (!isSolid(world, x, y + 1, z)) {
            return true;
        }
        Block above = world.getBlock(x, y + 1, z);
        BlockState state = LegacyStates.state(above, world.getBlockMetadata(x, y + 1, z));
        return state != null ? state.getBlock() instanceof FenceGateBlock : above instanceof BlockFenceGate;
    }

    /**
     * turnToBaseBlock: Block.pushEntitiesUp (what stands on the 15/16 high block goes up onto the full one), then dirt.
     */
    public static void turnToDirt(World world, int x, int y, int z) {
        AxisAlignedBB gained = AxisAlignedBB.getBoundingBox(x, y + 15.0D / 16.0D, z, x + 1, y + 1, z + 1);
        @SuppressWarnings("unchecked")
        List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(null, gained);
        for (Entity e : entities) {
            double up = y + 1 - e.boundingBox.minY;
            if (up <= 0.0D) {
                continue;
            }
            if (e instanceof EntityPlayerMP) {
                ((EntityPlayerMP) e).setPositionAndUpdate(e.posX, e.posY + up, e.posZ);
            } else {
                e.setPosition(e.posX, e.posY + up, e.posZ);
            }
        }
        world.setBlock(x, y, z, Blocks.dirt);
    }
}
