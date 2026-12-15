package com.futureold.mixins.early.waterlog;

import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.futureold.waterlog.WaterlogChunk;
import com.futureold.waterlog.data.ChunkMask;

/** The waterlogged cells live with the chunk: loaded, saved and unloaded together with it. */
@Mixin(Chunk.class)
public abstract class MixinChunk implements WaterlogChunk {

    @Unique
    private volatile ChunkMask futureold$wlMask;

    @Override
    public ChunkMask futureold$wlMaskOrNull() {
        return this.futureold$wlMask;
    }

    @Override
    public ChunkMask futureold$wlMask() {
        ChunkMask mask = this.futureold$wlMask;
        if (mask == null) {
            mask = new ChunkMask();
            this.futureold$wlMask = mask;
        }
        return mask;
    }

    @Override
    public void futureold$wlSetMask(ChunkMask mask) {
        this.futureold$wlMask = mask;
    }
}
