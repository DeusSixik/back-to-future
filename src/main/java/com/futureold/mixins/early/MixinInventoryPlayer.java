package com.futureold.mixins.early;

import net.minecraft.entity.player.InventoryPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.item.ModEnchantments;

/**
 * Player.dropEquipment: the items with Curse of Vanishing are gone before the inventory drops (destroyVanishingCursedItems;
 * 1.7.10 drops it on death only without keepInventory, as 26.3), the off hand's too (Modern Poses drops it after).
 */
@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer {

    @Inject(method = "dropAllItems", at = @At("HEAD"))
    private void futureold$vanishing(CallbackInfo ci) {
        ModEnchantments.destroyVanishing((InventoryPlayer) (Object) this);
    }
}
