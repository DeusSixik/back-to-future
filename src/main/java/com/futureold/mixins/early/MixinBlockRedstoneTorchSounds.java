package com.futureold.mixins.early;

import net.minecraft.block.BlockRedstoneTorch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/** A torch burnt out by toggling too fast: 26.3's burnout (level event 1502), not 1.7.10's random.fizz. */
@Mixin(BlockRedstoneTorch.class)
public abstract class MixinBlockRedstoneTorchSounds {

    @ModifyArg(
        method = "updateTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"),
        index = 3)
    private String futureold$burnout(String sound) {
        return FutureOld.MOD_ID + ":block.redstone_torch.burnout";
    }
}
