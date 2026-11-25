package com.futureold.mixins.early.client;

import net.minecraft.block.BlockFarmland;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The middle click picks farmland itself, as 26.3's (its item), not 1.7.10's dirt. */
@Mixin(BlockFarmland.class)
public abstract class MixinBlockFarmland {

    @Inject(method = "getItem", at = @At("HEAD"), cancellable = true)
    private void futureold$pickFarmland(World world, int x, int y, int z, CallbackInfoReturnable<Item> cir) {
        cir.setReturnValue(Item.getItemFromBlock((BlockFarmland) (Object) this));
    }
}
