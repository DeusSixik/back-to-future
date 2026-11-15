package com.futureold.mixins.early;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.Tridents;
import com.futureold.item.VanillaEnchantments;

/**
 * Impaling's damage (EnchantmentEffectComponents.DAMAGE of an entity type tag: item/Tridents) added to the held
 * item's enchantment bonus on a target (1.7.10 asks damage enchantments of the creature attribute only); 26.3's
 * Thorns and costs of 1.7.10's enchantments.
 */
@Mixin(EnchantmentHelper.class)
public abstract class MixinEnchantmentHelper {

    /** 26.3's Thorns of the victim's pieces (item/VanillaEnchantments; 1.7.10's: MixinEnchantmentThorns). */
    @Inject(method = "func_151384_a", at = @At("HEAD"))
    private static void futureold$thorns(EntityLivingBase victim, Entity attacker, CallbackInfo ci) {
        if (victim != null) {
            VanillaEnchantments.thorns(victim, attacker);
        }
    }

    /** The enchanting table's range of costs: 26.3's max_cost (item/VanillaEnchantments). */
    @Redirect(
        method = "mapEnchantmentData",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;getMaxEnchantability(I)I"))
    private static int futureold$maxCost(Enchantment e, int level) {
        return VanillaEnchantments.maxCost(e, level);
    }

    @Inject(method = "getEnchantmentModifierLiving", at = @At("RETURN"), cancellable = true)
    private static void futureold$impaling(EntityLivingBase attacker, EntityLivingBase target,
        CallbackInfoReturnable<Float> cir) {
        if (attacker != null && target != null) {
            float bonus = Tridents.impalingBonus(attacker.getHeldItem(), target);
            if (bonus > 0.0F) {
                cir.setReturnValue(cir.getReturnValue() + bonus);
            }
        }
    }
}
