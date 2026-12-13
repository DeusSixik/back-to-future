package com.futureold.mixins.early;

import net.minecraft.tileentity.TileEntityDispenser;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.LootContainers;

/**
 * DispenserBlockEntity.getRandomSlot unpacks the loot first (26.3): 1.7.10's picks the slot from its array, not
 * through getStackInSlot, so a powered dispenser of a jungle temple or trial chambers would find it empty
 * (MixinTileEntityLoot).
 */
@Mixin(TileEntityDispenser.class)
public abstract class MixinTileEntityDispenserLoot {

    @Inject(method = "func_146017_i", at = @At("HEAD"))
    private void futureold$unpackBeforeDispensing(CallbackInfoReturnable<Integer> cir) {
        LootContainers.unpack(this, null);
    }
}
