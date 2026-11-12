package com.futureold.mixins.early;

import net.minecraft.block.BlockEnderChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.PiglinAi;

/** EnderChestBlock.useWithoutItem: opening it angers the piglins about that see it (PiglinAi.angerNearbyPiglins). */
@Mixin(BlockEnderChest.class)
public abstract class MixinBlockEnderChest {

    @Inject(
        method = "onBlockActivated",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;displayGUIChest(Lnet/minecraft/inventory/IInventory;)V",
            shift = At.Shift.AFTER))
    private void futureold$angerPiglins(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
        float hy, float hz, CallbackInfoReturnable<Boolean> cir) {
        PiglinAi.angerNearbyPiglins(player, true);
    }
}
