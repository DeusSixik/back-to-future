package com.futureold.mixins.early.client;

import net.minecraft.entity.item.EntityMinecart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A moving minecart on the client starts its rolling sound (client/MinecartSound; none when it is added). */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecartSound {

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void futureold$rollingSound(CallbackInfo ci) {
        EntityMinecart cart = (EntityMinecart) (Object) this;
        if (cart.worldObj.isRemote) {
            com.futureold.client.MinecartSound.tick(cart);
        }
    }
}
