package com.futureold.mixins.early;

import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A mob takes the uncarved pumpkin (the pumpkin item of damage 4) in its hand, not on its head. */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLivingPumpkin {

    @Inject(method = "getArmorPosition", at = @At("HEAD"), cancellable = true)
    private static void futureold$uncarved(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.pumpkin) && stack.getItemDamage() == 4) {
            cir.setReturnValue(0);
        }
    }
}
