package com.futureold.mixins.early;

import net.minecraft.item.ItemFireball;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.FutureOld;

/** FireChargeItem.useOn's sound: item.firecharge.use, pitch 1 ± 0.2, not 1.7.10's flint and steel (fire.ignite). */
@Mixin(ItemFireball.class)
public abstract class MixinItemFireballSounds {

    @Redirect(
        method = "onItemUse",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"))
    private void futureold$use(World world, double x, double y, double z, String sound, float volume, float pitch) {
        world.playSoundEffect(
            x,
            y,
            z,
            FutureOld.MOD_ID + ":item.firecharge.use",
            1.0F,
            (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1.0F);
    }
}
