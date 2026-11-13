package com.futureold.mixins.early;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.ItemMace;

/**
 * 26.3's weapon enchantments on the mace: Fire Aspect (enchantable/fire_aspect) goes on it, and it and Smite and Bane
 * of Arthropods (enchantable/weapon: MixinEnchantmentDamage) only at the anvil, their primary_items being
 * enchantable/melee_weapon (swords and spears).
 */
@Mixin(Enchantment.class)
public abstract class MixinEnchantment {

    @Inject(method = "canApply", at = @At("HEAD"), cancellable = true)
    private void futureold$fireAspectOnMace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Enchantment.fireAspect && stack.getItem() instanceof ItemMace) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canApplyAtEnchantingTable", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$notAtTableOnMace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (stack.getItem() instanceof ItemMace && (self == Enchantment.fireAspect || self instanceof EnchantmentDamage)) {
            cir.setReturnValue(false);
        }
    }
}
