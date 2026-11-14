package com.futureold.mixins.early;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.ModPotions;

/** The brewing stand's reagent slot takes 26.3's reagents of the mod's recipes (item/ModPotions). */
@Mixin(targets = "net.minecraft.inventory.ContainerBrewingStand$Ingredient")
public abstract class MixinBrewingIngredientSlot {

    @Inject(method = "isItemValid", at = @At("RETURN"), cancellable = true)
    private void futureold$reagent(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && ModPotions.isReagent(stack)) {
            cir.setReturnValue(true);
        }
    }
}
