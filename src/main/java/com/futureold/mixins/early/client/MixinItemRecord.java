package com.futureold.mixins.early.client;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.7.10's discs are uncommon, as 26.3's (Items: rarity UNCOMMON), not rare. */
@Mixin(ItemRecord.class)
public abstract class MixinItemRecord {

    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void futureold$uncommon(ItemStack stack, CallbackInfoReturnable<EnumRarity> cir) {
        if (((Object) this).getClass() == ItemRecord.class) {
            cir.setReturnValue(EnumRarity.uncommon);
        }
    }
}
