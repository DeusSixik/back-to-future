package com.futureold.mixins.early;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.Tridents;

/**
 * Impaling's damage (EnchantmentEffectComponents.DAMAGE of an entity type tag: item/Tridents) added to the held
 * item's enchantment bonus on a target (1.7.10 asks damage enchantments of the creature attribute only).
 */
@Mixin(EnchantmentHelper.class)
public abstract class MixinEnchantmentHelper {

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
