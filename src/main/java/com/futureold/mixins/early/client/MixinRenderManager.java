package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.client.RenderModBoat;

/**
 * A boat's passengers are drawn by their boat, before its water patch (client/RenderModBoat), not in the world's run
 * of entities.
 */
@Mixin(RenderManager.class)
public abstract class MixinRenderManager {

    @Inject(method = "renderEntityStatic", at = @At("HEAD"), cancellable = true)
    private void futureold$boatRiders(Entity entity, float partial, boolean silent,
        CallbackInfoReturnable<Boolean> cir) {
        if (!RenderModBoat.drawingRiders && RenderModBoat.inBoat(entity)) {
            cir.setReturnValue(true);
        }
    }
}
