package com.futureold.mixins.early.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.EntityLlama;

/**
 * The inventory key on a llama or a nautilus opens its inventory (26.3: a vehicle with a custom inventory screen): 1.7.10 asks the
 * server for it (action 7, MixinNetHandlerPlayServer) only on a horse.
 */
@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {

    @Shadow
    @Final
    private Minecraft mc;

    @Inject(method = "func_110738_j", at = @At("HEAD"), cancellable = true)
    private void futureold$llamaInventory(CallbackInfoReturnable<Boolean> cir) {
        if (this.mc.thePlayer != null && (this.mc.thePlayer.ridingEntity instanceof EntityLlama
            || this.mc.thePlayer.ridingEntity instanceof com.futureold.entity.EntityModNautilus)) {
            cir.setReturnValue(true);
        }
    }
}
