package com.futureold.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.futureold.block.BlockScaffolding;
import com.futureold.block.ModBlocks;

/**
 * 26.3's FallLocation.blockToFallLocation for the climbable blocks 1.7.10's CombatTracker has no word for (it names the
 * ladder and the vine): a trapdoor is a ladder, then the weeping and twisting vines, scaffolding, any other
 * other_climbable (death.fell.accident.*; MixinCombatTracker).
 */
public final class FallLocations {

    private FallLocations() {}

    /** Where the fighter on a climbable block falls from, if 1.7.10 has not named it. */
    public static String of(EntityLivingBase fighter) {
        Block b = fighter.worldObj.getBlock(
            MathHelper.floor_double(fighter.posX),
            MathHelper.floor_double(fighter.boundingBox.minY),
            MathHelper.floor_double(fighter.posZ));
        if (b instanceof BlockTrapDoor) {
            return "ladder";
        }
        if (b == ModBlocks.get("weeping_vines") || b == ModBlocks.get("weeping_vines_plant")) {
            return "weeping_vines";
        }
        if (b == ModBlocks.get("twisting_vines") || b == ModBlocks.get("twisting_vines_plant")) {
            return "twisting_vines";
        }
        return b instanceof BlockScaffolding ? "scaffolding" : "other_climbable";
    }
}
