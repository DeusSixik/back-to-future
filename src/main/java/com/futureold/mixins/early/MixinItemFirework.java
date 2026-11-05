package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFirework;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.Elytra;

/**
 * A firework rocket used while gliding pushes the player (FireworkRocketItem.use, entity/Elytra.useRocket); used on
 * a block while gliding, it is not placed there but used the same way (FireworkRocketItem.useOn passes).
 */
@Mixin(ItemFirework.class)
public abstract class MixinItemFirework extends Item {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void futureold$notWhileGliding(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (Elytra.isFlying(player)) {
            cir.setReturnValue(false);
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return Elytra.useRocket(stack, world, player);
    }
}
