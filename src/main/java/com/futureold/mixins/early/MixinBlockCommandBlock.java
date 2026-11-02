package com.futureold.mixins.early;

import net.minecraft.block.BlockCommandBlock;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The command block faces the placer, as 26.3's (its front, back and sides drawn by the client's mixin): the facing
 * is kept in meta bits 1 to 3 as 1.7.10's side xor 1 (so that the blocks of old worlds face up); bit 0 stays vanilla's
 * "triggered".
 */
@Mixin(BlockCommandBlock.class)
public abstract class MixinBlockCommandBlock {

    @Inject(method = "onBlockPlacedBy", at = @At("TAIL"))
    private void futureold$facing(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack,
        CallbackInfo ci) {
        int facing = BlockPistonBase.determineOrientation(world, x, y, z, placer);
        int meta = world.getBlockMetadata(x, y, z) & 1 | (facing ^ 1) << 1;
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
    }
}
