package com.futureold.mixins.early;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.item.BoneMealSounds;

/** The dispenser's bone meal (Bootstrap's dye behavior): 26.3's level event 1505, with its sound (item/BoneMealSounds). */
@Mixin(targets = "net.minecraft.init.Bootstrap$13")
public abstract class MixinDispenseBoneMealSounds {

    @Redirect(
        method = "dispenseStack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playAuxSFX(IIIII)V"))
    private void futureold$grown(World world, int event, int x, int y, int z, int data) {
        BoneMealSounds.grown(world, event, x, y, z, data);
    }
}
