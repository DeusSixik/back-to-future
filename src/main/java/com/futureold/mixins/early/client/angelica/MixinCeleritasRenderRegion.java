package com.futureold.mixins.early.client.angelica;

import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.embeddedt.embeddium.impl.render.chunk.region.RenderRegion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.ChunkFade;

/**
 * When Celeritas's sections are first built (its load time, which its fade counts from) and when they go: for 26.3's
 * rule of drawing a section's entities once it is 0.3 faded in (client/ChunkFade). Only the first build: Celeritas
 * stamps every rebuild, so a section rebuilt often never finished fading and stayed tinted with the fog (1.7.10's End
 * marks its sections for render on every light check: the sky light it computes cannot be stored there); 26.3 fades a
 * section in once, as the mod's renderer without Angelica (MixinWorldRendererFade).
 */
@Pseudo
@Mixin(value = RenderRegion.class, remap = false)
public abstract class MixinCeleritasRenderRegion {

    @Shadow
    @Final
    private long[] sectionLoadTimes;

    /** A section already built keeps its first load time (addSection and removeSection zero it). */
    @Inject(method = "updateSectionLoadTime", at = @At("HEAD"), cancellable = true)
    private void futureold$firstBuildOnly(RenderSection section, CallbackInfo ci) {
        if (this.sectionLoadTimes[section.getSectionIndex()] != 0L) {
            ci.cancel();
        }
    }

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
