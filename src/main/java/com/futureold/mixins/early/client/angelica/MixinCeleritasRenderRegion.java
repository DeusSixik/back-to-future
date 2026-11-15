package com.futureold.mixins.early.client.angelica;

import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.embeddedt.embeddium.impl.render.chunk.region.RenderRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.ChunkFade;

/**
 * When Celeritas's sections are first built (its load time, which its fade counts from) and when they go: for 26.3's
 * rule of drawing a section's entities once it is 0.3 faded in (client/ChunkFade).
 */
@Pseudo
@Mixin(value = RenderRegion.class, remap = false)
public abstract class MixinCeleritasRenderRegion {

    @Inject(method = "updateSectionLoadTime", at = @At("RETURN"))
    private void futureold$built(RenderSection section, CallbackInfo ci) {
        ChunkFade.built(section.getChunkX(), section.getChunkY(), section.getChunkZ(), ChunkFade.now());
    }

    @Inject(method = "addSection", at = @At("HEAD"))
    private void futureold$added(RenderSection section, CallbackInfo ci) {
        ChunkFade.built(section.getChunkX(), section.getChunkY(), section.getChunkZ(), 0.0F);
    }

    @Inject(method = "removeSection", at = @At("HEAD"))
    private void futureold$removed(RenderSection section, CallbackInfo ci) {
        ChunkFade.built(section.getChunkX(), section.getChunkY(), section.getChunkZ(), 0.0F);
    }
}
