package com.futureold.mixins.early;

import net.minecraft.enchantment.EnchantmentThorns;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.7.10's Thorns hook is left empty: 26.3's Thorns works piece by piece (item/VanillaEnchantments.thorns, run from
 * EnchantmentHelper.func_151384_a: MixinEnchantmentHelper), and 1.7.10's call, given only a level, cannot tell the
 * piece.
 */
@Mixin(EnchantmentThorns.class)
public abstract class MixinEnchantmentThorns {

    @Inject(method = "func_151367_b", at = @At("HEAD"), cancellable = true)
    private void futureold$byPiece(EntityLivingBase victim, Entity attacker, int level, CallbackInfo ci) {
        ci.cancel();
    }
}
