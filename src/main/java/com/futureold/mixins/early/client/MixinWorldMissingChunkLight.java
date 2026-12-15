package com.futureold.mixins.early.client;

import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The client's light stops at the chunks it does not have. 1.7.10's client says every chunk exists, and one missing is
 * an EmptyChunk that keeps no light: a light update at the edge of the view found a new value in each of its blocks,
 * could not store it and went over the same blocks again until its queue of 32768 was full (up to 30 ms an update, and
 * tens of them a frame where water flows at the edge of a new world). Its blocks' light is what it answers: none.
 */
@Mixin(World.class)
public abstract class MixinWorldMissingChunkLight {

    @Shadow
    public boolean isRemote;

    @Inject(method = "computeLightValue", at = @At("HEAD"), cancellable = true)
    private void futureold$missingChunk(int x, int y, int z, EnumSkyBlock type, CallbackInfoReturnable<Integer> cir) {
        if (this.isRemote && ((World) (Object) this).getChunkFromChunkCoords(x >> 4, z >> 4)
            .isEmpty()) {
            cir.setReturnValue(0);
        }
    }
}
