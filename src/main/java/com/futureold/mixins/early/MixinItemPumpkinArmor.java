package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only the carved pumpkin is worn (26.3's Equippable): not the uncarved one, the pumpkin item of damage 4. */
@Mixin(Item.class)
public abstract class MixinItemPumpkinArmor {

    @Inject(method = "isValidArmor", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$uncarved(ItemStack stack, int armorType, Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Item.getItemFromBlock(Blocks.pumpkin) && stack != null && stack.getItemDamage() == 4) {
            cir.setReturnValue(false);
        }
    }
}
