package com.futureold.mixins.early.client;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.EffectParticles;

/** The mod's level events (entity/Potions: a potion's splash, the dragon's breath, a teleport), drawn as 26.3's. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal {

    @Shadow
    private WorldClient theWorld;

    @Inject(method = "broadcastSound", at = @At("HEAD"), cancellable = true)
    private void futureold$globalEvent(int type, int x, int y, int z, int data, CallbackInfo ci) {
        if (this.theWorld != null && EffectParticles.globalEvent(this.theWorld, type, x, y, z)) {
            ci.cancel();
        }
    }

    @Inject(method = "playAuxSFX", at = @At("HEAD"), cancellable = true)
    private void futureold$levelEvent(EntityPlayer player, int type, int x, int y, int z, int data, CallbackInfo ci) {
        if (this.theWorld != null && EffectParticles.levelEvent(this.theWorld, type, x, y, z, data)) {
            ci.cancel();
        }
    }
}
