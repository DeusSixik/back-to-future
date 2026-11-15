package com.futureold.mixins.early;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityFishHook;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.PotionEffects26;

/**
 * FishingHook's loot: its luck is Luck of the Sea's and the angler's (Player.getLuck: luck and bad luck,
 * entity/PotionEffects26). 1.7.10 weighs junk and treasure by Luck of the Sea alone (Forge's FishingHooks): the
 * angler's luck counts as more levels of it (less under bad luck).
 */
@Mixin(EntityFishHook.class)
public abstract class MixinEntityFishHook {

    @Redirect(
        method = "func_146033_f",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;func_151386_g(Lnet/minecraft/entity/EntityLivingBase;)I"))
    private int futureold$luck(EntityLivingBase angler) {
        return EnchantmentHelper.func_151386_g(angler) + PotionEffects26.luck(angler);
    }
}
