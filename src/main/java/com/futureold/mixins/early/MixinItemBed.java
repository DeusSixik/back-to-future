package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.BlockModBed;

/** Vanilla's bed item places the mod's red bed (26.3's model and bounce) instead of vanilla's. */
@Mixin(ItemBed.class)
public abstract class MixinItemBed {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void futureold$place(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(BlockModBed.place("red", stack, player, world, x, y, z, side));
    }
}
