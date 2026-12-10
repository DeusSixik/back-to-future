package com.futureold.mixins.early.client;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.multiplayer.WorldClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A minecart added to the client world starts no sound: its looping sound held a channel, silent, as long as the cart
 * stood (a mineshaft's chest minecarts took every channel). The cart starts it when it moves (client/MinecartSound,
 * MixinEntityMinecartSound).
 */
@Mixin(WorldClient.class)
public abstract class MixinWorldClientMinecartSound {

    @Redirect(
        method = "spawnEntityInWorld",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/audio/SoundHandler;playSound(Lnet/minecraft/client/audio/ISound;)V"))
    private void futureold$noIdleMinecartSound(SoundHandler handler, ISound sound) {}
}
