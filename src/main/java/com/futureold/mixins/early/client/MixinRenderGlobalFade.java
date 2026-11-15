package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.RenderGlobal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.ChunkFade;
import com.futureold.client.TerrainShader;

/**
 * The sections' display lists drawn by 26.3's terrain program (client/TerrainShader: fog and chunk fade); renderers
 * made anew (another world, the settings) fade in again, as 26.3's allChanged.
 */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobalFade {

    @Inject(method = "renderAllRenderLists", at = @At("HEAD"))
    private void futureold$terrainProgram(int pass, double partial, CallbackInfo ci) {
        TerrainShader.begin();
    }

    @Inject(method = "renderAllRenderLists", at = @At("RETURN"))
    private void futureold$terrainProgramEnd(int pass, double partial, CallbackInfo ci) {
        TerrainShader.end();
    }

    @Inject(method = "loadRenderers", at = @At("HEAD"))
    private void futureold$forgetSections(CallbackInfo ci) {
        if (!ChunkFade.angelica()) {
            ChunkFade.clear();
        }
    }
}
