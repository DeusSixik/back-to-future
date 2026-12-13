package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;

/** FishingRodItem.use: the bobber reeled in is heard (1.7.10 is silent). Its cast — MixinItemThrowSounds. */
@Mixin(ItemFishingRod.class)
public abstract class MixinItemFishingRod {

    @Inject(
        method = "onItemRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"))
    private void futureold$retrieve(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        world.playSoundAtEntity(player, FutureOld.MOD_ID + ":entity.fishing_bobber.retrieve", 1.0F,
            0.4F / (world.rand.nextFloat() * 0.4F + 0.8F));
    }
}
