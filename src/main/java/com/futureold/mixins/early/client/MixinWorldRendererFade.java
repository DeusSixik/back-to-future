package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.ChunkFade;
import com.futureold.client.TerrainShader;

/**
 * 26.3's chunk fade for 1.7.10's renderer of a section (client/ChunkFade): when it was first built in its place, once
 * its chunk is there (an unloaded chunk is built empty), forgotten when it moves; put in its display lists for
 * client/TerrainShader. Not under Angelica, whose renderer does not use these.
 */
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRendererFade {

    @Shadow
    public World worldObj;
    @Shadow
    public int posX;
    @Shadow
    public int posY;
    @Shadow
    public int posZ;
    @Shadow
    public boolean needsUpdate;

    @Unique
    private float futureold$built;

    @Inject(method = "setPosition", at = @At("HEAD"))
    private void futureold$moved(int x, int y, int z, CallbackInfo ci) {
        if (x != this.posX || y != this.posY || z != this.posZ) {
            if (this.futureold$built > 0.0F) {
                ChunkFade.built(this.posX >> 4, this.posY >> 4, this.posZ >> 4, 0.0F);
            }
            this.futureold$built = 0.0F;
        }
    }

    @Inject(method = "updateRenderer", at = @At("HEAD"))
    private void futureold$build(EntityLivingBase viewer, CallbackInfo ci) {
        if (this.needsUpdate && this.futureold$built <= 0.0F && this.worldObj != null && !ChunkFade.angelica()
            && !this.worldObj.getChunkFromBlockCoords(this.posX, this.posZ)
                .isEmpty()) {
            this.futureold$built = ChunkFade.now();
            ChunkFade.built(this.posX >> 4, this.posY >> 4, this.posZ >> 4, this.futureold$built);
        }
    }

    /** In the pass's display list, before its vertices (after glNewList, its matrix and Forge's hook). */
    @Inject(
        method = "preRenderBlocks",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;startDrawingQuads()V"))
    private void futureold$putBuilt(int pass, CallbackInfo ci) {
        TerrainShader.putBuilt(this.futureold$built);
    }
}
