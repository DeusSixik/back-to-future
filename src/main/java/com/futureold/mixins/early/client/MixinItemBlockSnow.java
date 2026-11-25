package com.futureold.mixins.early.client;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The client's check before it sends a block's placing (canPlaceItemBlockOnSide): 1.7.10 aims it at a clicked snow
 * layer itself whatever its height, so on a full one (8 layers, not replaceable) it failed and nothing was sent, while
 * the server (onItemUse) places beside it. Here, as onItemUse: only a single layer is replaced, a full one is placed
 * on the clicked side, as 26.3's (a full snow layer is not replaceable, snow survives on it).
 */
@Mixin(ItemBlock.class)
public abstract class MixinItemBlockSnow {

    @Inject(method = "func_150936_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$fullSnow(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack,
        CallbackInfoReturnable<Boolean> cir) {
        if (world.getBlock(x, y, z) != Blocks.snow_layer || world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
            return;
        }
        int tx = x + Facing.offsetsXForSide[side];
        int ty = y + Facing.offsetsYForSide[side];
        int tz = z + Facing.offsetsZForSide[side];
        cir.setReturnValue(
            world.canPlaceEntityOnSide(((ItemBlock) (Object) this).field_150939_a, tx, ty, tz, false, side,
                (Entity) null, stack));
    }
}
