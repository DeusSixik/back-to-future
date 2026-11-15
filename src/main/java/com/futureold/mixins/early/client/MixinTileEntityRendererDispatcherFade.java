package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.ChunkFade;

/** 26.3: a section's block entities are drawn once it is 0.3 faded in (client/ChunkFade). */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class MixinTileEntityRendererDispatcherFade {

    @Inject(method = "renderTileEntity", at = @At("HEAD"), cancellable = true)
    private void futureold$fading(TileEntity tile, float partial, CallbackInfo ci) {
        if (!ChunkFade.drawn(tile)) {
            ci.cancel();
        }
    }
}
