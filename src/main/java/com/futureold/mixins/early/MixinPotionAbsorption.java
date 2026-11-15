package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionAbsoption;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.VanillaEffects;

/**
 * AbsorptionMobEffect with its max_absorption: added, the absorption is at least 4 a level (1.7.10 adds 4 a level);
 * removed, none is left over the max of nothing (1.7.10 takes 4 a level away). Its end once the absorption is gone:
 * entity/VanillaEffects.
 */
@Mixin(PotionAbsoption.class)
public abstract class MixinPotionAbsorption {

    @Redirect(
        method = "applyAttributesModifiersToEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setAbsorptionAmount(F)V"))
    private void futureold$added(EntityLivingBase e, float added) {
        VanillaEffects.absorptionAdded(e, added - e.getAbsorptionAmount());
    }

    @Redirect(
        method = "removeAttributesModifiersFromEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setAbsorptionAmount(F)V"))
    private void futureold$removed(EntityLivingBase e, float left) {
        VanillaEffects.absorptionRemoved(e);
    }
}
