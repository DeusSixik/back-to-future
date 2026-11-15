package com.futureold.mixins.late;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NEI's spawner item (codechicken.nei.ItemMobSpawner, which takes vanilla's place; its damage the entity's id): the
 * plain one (damage 0) is 26.3's empty spawner, not NEI's pig - it sets no entity when placed (nor sends it to the
 * server) and names none in its tooltip. Those of other damage keep their mob.
 */
@Mixin(targets = "codechicken.nei.ItemMobSpawner")
public abstract class MixinNEIItemMobSpawner {

    @Inject(method = "getMobTypeFromItemStack", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$empty(ItemStack stack, CallbackInfoReturnable<String> cir) {
        if (stack.getItemDamage() == 0) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "addInformation", at = @At("HEAD"), cancellable = true)
    private void futureold$noMob(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced,
        CallbackInfo ci) {
        if (stack.getItemDamage() == 0) {
            ci.cancel();
        }
    }
}
