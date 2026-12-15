package com.futureold.mixins.early.client;

import net.minecraft.client.resources.data.AnimationMetadataSection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.futureold.client.SmoothSprites;

/** Keeps 26.4's "interpolate" of a texture's animation (client/SmoothSprites). */
@Mixin(AnimationMetadataSection.class)
public abstract class MixinAnimationMetadataSection implements SmoothSprites.Section {

    @Unique
    private boolean futureold$interpolated;

    @Override
    public boolean futureold$interpolated() {
        return this.futureold$interpolated;
    }

    @Override
    public void futureold$setInterpolated() {
        this.futureold$interpolated = true;
    }
}
