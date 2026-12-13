package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEmptyMap;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;

/** EmptyMapItem.use: a new map is drawn with the cartography table's sound (ui.cartography_table.take_result). */
@Mixin(ItemEmptyMap.class)
public abstract class MixinItemEmptyMapSounds {

    @Inject(method = "onItemRightClick", at = @At("HEAD"))
    private void futureold$draw(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        if (!world.isRemote) {
            world.playSoundAtEntity(player, FutureOld.MOD_ID + ":ui.cartography_table.take_result", 1.0F, 1.0F);
        }
    }
}
