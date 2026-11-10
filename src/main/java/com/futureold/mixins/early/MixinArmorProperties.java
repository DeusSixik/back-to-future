package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.ISpecialArmor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.Armor;

/** A player's armor by 26.3's rules (entity/Armor), unless it wears another mod's ISpecialArmor. */
@Mixin(value = ISpecialArmor.ArmorProperties.class, remap = false)
public abstract class MixinArmorProperties {

    @Inject(method = "ApplyArmor", at = @At("HEAD"), cancellable = true)
    private static void futureold$armor(EntityLivingBase entity, ItemStack[] inventory, DamageSource source,
        double damage, CallbackInfoReturnable<Float> cir) {
        if (!Armor.foreign(inventory)) {
            cir.setReturnValue(Armor.absorb(entity, inventory, source, (float) damage));
        }
    }
}
