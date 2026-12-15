package com.futureold.mixins.early.client;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/**
 * The client checks the sky's light of the columns whose height changed (recheckGaps) when it has the chunks around, as
 * the server does: the check is there, but 1.7.10's client says every chunk exists. At the edge of the view the light the
 * server sent was taken away on the side of a missing chunk. The columns wait in the chunk until then.
 */
@Mixin(Chunk.class)
public abstract class MixinChunkMissingNeighbourGaps {

    @Shadow
    public World worldObj;

    @Shadow
    @Final
    public int xPosition;

    @Shadow
    @Final
    public int zPosition;

    @ModifyExpressionValue(
        method = "recheckGaps",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doChunksNearChunkExist(IIII)Z"))
    private boolean futureold$neighboursThere(boolean exist) {
        if (!exist || !this.worldObj.isRemote) {
            return exist;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (this.worldObj.getChunkFromChunkCoords(this.xPosition + dx, this.zPosition + dz)
                    .isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
