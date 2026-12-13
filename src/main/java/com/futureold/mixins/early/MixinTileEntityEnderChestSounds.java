package com.futureold.mixins.early;

import net.minecraft.tileentity.TileEntityEnderChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/** The ender chest's own open and close of 26.3 (1.7.10's are the chest's), at the same volume and pitch. */
@Mixin(TileEntityEnderChest.class)
public abstract class MixinTileEntityEnderChestSounds {

    @ModifyArg(
        method = "updateEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V", ordinal = 0),
        index = 3)
    private String futureold$open(String sound) {
        return FutureOld.MOD_ID + ":block.ender_chest.open";
    }

    @ModifyArg(
        method = "updateEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V", ordinal = 1),
        index = 3)
    private String futureold$close(String sound) {
        return FutureOld.MOD_ID + ":block.ender_chest.close";
    }
}
