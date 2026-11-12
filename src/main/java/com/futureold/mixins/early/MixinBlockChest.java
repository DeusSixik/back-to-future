package com.futureold.mixins.early;

import net.minecraft.block.BlockChest;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.EntityCat;

/**
 * ChestBlock.isCatSittingOnChest: the mod's cat sitting on a chest keeps it shut, as 1.7.10's ocelot does. Opening it
 * angers the piglins about that see it (ChestBlock.useWithoutItem: PiglinAi.angerNearbyPiglins).
 */
@Mixin(BlockChest.class)
public abstract class MixinBlockChest {

    @Inject(
        method = "onBlockActivated",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;displayGUIChest(Lnet/minecraft/inventory/IInventory;)V",
            shift = At.Shift.AFTER))
    private void futureold$angerPiglins(World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player,
        int side, float hx, float hy, float hz, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        com.futureold.entity.PiglinAi.angerNearbyPiglins(player, true);
    }

    @Inject(method = "func_149953_o", at = @At("RETURN"), cancellable = true)
    private static void futureold$catOnChest(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && EntityCat.sittingOn(world, x, y, z)) {
            cir.setReturnValue(true);
        }
    }
}
