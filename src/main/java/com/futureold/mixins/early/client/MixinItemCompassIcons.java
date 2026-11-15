package com.futureold.mixins.early.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.client.CompassNeedles;
import com.futureold.item.Compasses;

/**
 * The lodestone compass (1.7.10's compass, a plain Item, with a tracker: item/Compasses) on the client: its needle
 * points to its lodestone (client/CompassNeedles) instead of 1.7.10's animated sprite, which points to the spawn, and
 * it glints (CompassItem.isFoil). In a slot or a frame — getIconIndex; in a player's hand — Forge's getIcon with the
 * player.
 */
@Mixin(Item.class)
public abstract class MixinItemCompassIcons {

    @Inject(method = "getIconIndex", at = @At("HEAD"), cancellable = true)
    private void futureold$needle(ItemStack stack, CallbackInfoReturnable<IIcon> cir) {
        if ((Object) this == Items.compass && Compasses.isLodestoneCompass(stack)) {
            cir.setReturnValue(CompassNeedles.lodestone(stack, null));
        }
    }

    @Inject(
        method = "getIcon(Lnet/minecraft/item/ItemStack;ILnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;I)Lnet/minecraft/util/IIcon;",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void futureold$heldNeedle(ItemStack stack, int pass, EntityPlayer player, ItemStack using, int remaining,
        CallbackInfoReturnable<IIcon> cir) {
        if ((Object) this == Items.compass && Compasses.isLodestoneCompass(stack)) {
            cir.setReturnValue(CompassNeedles.lodestone(stack, player));
        }
    }

    @Inject(method = "hasEffect(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void futureold$foil(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Items.compass && Compasses.isLodestoneCompass(stack)) {
            cir.setReturnValue(true);
        }
    }
}
