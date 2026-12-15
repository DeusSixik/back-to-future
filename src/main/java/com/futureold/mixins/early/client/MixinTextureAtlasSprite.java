package com.futureold.mixins.early.client;

import java.awt.image.BufferedImage;
import java.util.List;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.data.AnimationMetadataSection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.SmoothSprites;

/** 26.4's interpolated texture animations: every tick the mix of the frame and the next one (client/SmoothSprites). */
@Mixin(TextureAtlasSprite.class)
public abstract class MixinTextureAtlasSprite {

    @Shadow
    protected List<int[][]> framesTextureData;

    @Shadow
    private AnimationMetadataSection animationMetadata;

    @Shadow
    protected int originX;

    @Shadow
    protected int originY;

    @Shadow
    protected int width;

    @Shadow
    protected int height;

    @Shadow
    protected int frameCounter;

    @Shadow
    protected int tickCounter;

    @Unique
    private boolean futureold$interpolated;

    @Unique
    private int[][] futureold$mixed;

    /** Kept on the sprite: the section itself is made anew for an animation without a frame list. */
    @Inject(method = "loadSprite", at = @At("RETURN"))
    private void futureold$loadInterpolated(BufferedImage[] images, AnimationMetadataSection section,
        boolean anisotropic, CallbackInfo ci) {
        // A subclass animates itself (Angelica's InterpolatedIcon does this very thing)
        this.futureold$interpolated = section != null && ((SmoothSprites.Section) section).futureold$interpolated()
            && (Object) this.getClass() == TextureAtlasSprite.class;
        this.futureold$mixed = null;
    }

    @Inject(method = "updateAnimation", at = @At("RETURN"))
    private void futureold$interpolate(CallbackInfo ci) {
        if (!this.futureold$interpolated) {
            return;
        }
        int count = this.animationMetadata.getFrameCount();
        int from = this.animationMetadata.getFrameIndex(this.frameCounter);
        int to = this.animationMetadata.getFrameIndex((this.frameCounter + 1) % count);
        int frames = this.framesTextureData.size();
        if (from < 0 || from >= frames || to < 0 || to >= frames) {
            return;
        }
        float progress = (float) this.tickCounter / this.animationMetadata.getFrameTimeSingle(this.frameCounter);
        this.futureold$mixed = SmoothSprites.mix(
            this.framesTextureData.get(from),
            this.framesTextureData.get(to),
            progress,
            this.futureold$mixed);
        SmoothSprites
            .upload(this, this.futureold$mixed, this.width, this.height, this.originX, this.originY);
    }
}
