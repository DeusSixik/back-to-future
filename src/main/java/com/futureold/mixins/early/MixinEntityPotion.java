package com.futureold.mixins.early;

import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Potions;

/** A thrown splash potion hits as 26.3's (Potions.impact). */
@Mixin(EntityPotion.class)
public abstract class MixinEntityPotion {

    @Shadow
    private ItemStack potionDamage;

    @Inject(method = "onImpact", at = @At("HEAD"), cancellable = true)
    private void futureold$impact(MovingObjectPosition hit, CallbackInfo ci) {
        Potions.impact((EntityPotion) (Object) this, hit, this.potionDamage, false);
        ci.cancel();
    }
}
