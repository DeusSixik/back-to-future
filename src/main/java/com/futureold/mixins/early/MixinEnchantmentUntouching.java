package com.futureold.mixins.early;

import net.minecraft.enchantment.EnchantmentUntouching;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.3's Silk Touch goes on enchantable/mining_loot, which has no shears (1.7.10's takes them before its type). */
@Mixin(EnchantmentUntouching.class)
public abstract class MixinEnchantmentUntouching {

    @Inject(method = "canApply", at = @At("HEAD"), cancellable = true)
    private void futureold$notOnShears(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() == Items.shears) {
            cir.setReturnValue(false);
        }
    }
}
