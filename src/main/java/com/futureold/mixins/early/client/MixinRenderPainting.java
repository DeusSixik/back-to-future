package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.entity.RenderPainting;
import net.minecraft.entity.item.EntityPainting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.PaintingRender;

/** 26.3's paintings drawn as PaintingRenderer (client/PaintingRender); other mods' arts as 1.7.10's. */
@Mixin(RenderPainting.class)
public abstract class MixinRenderPainting {

    @Inject(method = "doRender(Lnet/minecraft/entity/item/EntityPainting;DDDFF)V", at = @At("HEAD"), cancellable = true)
    private void futureold$draw(EntityPainting painting, double x, double y, double z, float yaw, float partial,
        CallbackInfo ci) {
        if (PaintingRender.draw(painting, x, y, z, yaw)) {
            ci.cancel();
        }
    }
}
