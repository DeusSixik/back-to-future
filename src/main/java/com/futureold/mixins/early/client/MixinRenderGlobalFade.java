package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.RenderGlobal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.ChunkFade;
import com.futureold.client.TerrainShader;

/**
 * The sections' display lists drawn by 26.3's terrain program (client/TerrainShader: fog and chunk fade); renderers
 * made anew (another world, the settings) fade in again, as 26.3's allChanged. The sky as 26.3's SkyRenderer: no
 * dark plane at the horizon's height while the eyes are above it.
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

    /**
     * renderSky's d0, the eyes' height over the horizon: 1.7.10 draws its sky's lower plane in a dark sky color at the
     * horizon's height always, a band past the world's edge when seen from above; 26.3 draws its dark disc only below
     * the horizon (shouldRenderDarkDisc). Above it, the plane is put far below the far clipping plane (the part below
     * the horizon, d0 &lt; 0, is left as it is).
     */
    @ModifyVariable(method = "renderSky", at = @At("STORE"), ordinal = 0, require = 0)
    private double futureold$noBandAboveHorizon(double aboveHorizon) {
        return aboveHorizon >= 0.0D ? 1.0E7D : aboveHorizon;
    }
}
