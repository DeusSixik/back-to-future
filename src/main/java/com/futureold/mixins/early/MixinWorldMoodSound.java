package com.futureold.mixins.early;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.7.10's cave sound, which the server plays at a dark spot near a player now and then: not played, 26.3's mood is
 * the client's (BiomeAmbientSoundsHandler, client/AmbientSounds26). Its countdown still runs. Not required: a mod that
 * rewrites the method keeps 1.7.10's sound.
 */
@Mixin(World.class)
public abstract class MixinWorldMoodSound {

    @Redirect(
        method = "func_147467_a",
        require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"))
    private void futureold$noCaveSound(World world, double x, double y, double z, String sound, float volume,
        float pitch) {}
}
