package com.futureold.mixins.early;

import java.util.List;

import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.ModPotions;

/** 26.3's durations of the potions 1.7.10's bits hold (item/ModPotions.durations). */
@Mixin(PotionHelper.class)
public abstract class MixinPotionHelper {

    @Inject(method = "getPotionEffects(IZ)Ljava/util/List;", at = @At("RETURN"))
    private static void futureold$durations(int damage, boolean all, CallbackInfoReturnable<List<PotionEffect>> cir) {
        ModPotions.durations(damage, cir.getReturnValue());
    }
}
