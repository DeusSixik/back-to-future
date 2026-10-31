package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.ItemModSign;

/** Vanilla's sign item places the mod's oak sign (26.3's: both sides, colors, glow, wax) instead of vanilla's. */
@Mixin(ItemSign.class)
public abstract class MixinItemSign {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void futureold$place(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(ItemModSign.place("oak_sign", stack, player, world, x, y, z, side));
    }
}
