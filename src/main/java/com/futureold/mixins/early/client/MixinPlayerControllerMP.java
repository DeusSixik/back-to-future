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
 * The inventory key on a llama, a nautilus or a camel (from either place) opens its inventory (26.3: a vehicle with a custom inventory screen): 1.7.10 asks the
 * server for it (action 7, MixinNetHandlerPlayServer) only on a horse.
 */
@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {

    @Shadow
    @Final
    private Minecraft mc;

    @Inject(method = "func_110738_j", at = @At("HEAD"), cancellable = true)
    private void futureold$llamaInventory(CallbackInfoReturnable<Boolean> cir) {
        if (this.mc.thePlayer == null) {
            return;
        }
        net.minecraft.entity.Entity vehicle = this.mc.thePlayer.ridingEntity;
        if (vehicle instanceof com.futureold.entity.EntityBoatSeat) {
            vehicle = ((com.futureold.entity.EntityBoatSeat) vehicle).vehicle();
        }
        if (vehicle instanceof EntityLlama || vehicle instanceof com.futureold.entity.EntityModNautilus
            || vehicle instanceof com.futureold.entity.EntityCamel) {
            cir.setReturnValue(true);
        }
    }
}
