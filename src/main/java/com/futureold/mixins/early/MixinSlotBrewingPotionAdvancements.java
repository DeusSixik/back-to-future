package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.advancement.Triggers;

/** brewed_potion (advancement/): a potion taken from the brewing stand's bottle slots (26.3's PotionSlot.onTake). */
@Mixin(targets = "net.minecraft.inventory.ContainerBrewingStand$Potion")
public abstract class MixinSlotBrewingPotionAdvancements {

    @Inject(method = "onPickupFromSlot", at = @At("HEAD"))
    private void futureold$brewed(EntityPlayer player, ItemStack stack, CallbackInfo ci) {
        if (stack != null && stack.getItem() instanceof ItemPotion && !player.worldObj.isRemote) {
            Triggers.brewedPotion(player);
        }
    }
}
