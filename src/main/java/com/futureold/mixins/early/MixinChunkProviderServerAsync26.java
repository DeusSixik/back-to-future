package com.futureold.mixins.early;

import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.worldgen.platform.ChunkProvider26;

/**
 * A new chunk a player is to see (Forge's loadChunk with a callback) of a world 26.4's generator makes without
 * ExtendedHeight comes when the worker threads have it (worldgen/platform/ChunkWorkers); the server does not wait.
 */
@Mixin(ChunkProviderServer.class)
public abstract class MixinChunkProviderServerAsync26 {

    @Shadow
    public WorldServer worldObj;

    @Inject(
        method = "loadChunk(IILjava/lang/Runnable;)Lnet/minecraft/world/chunk/Chunk;",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void futureold$defer(int x, int z, Runnable callback, CallbackInfoReturnable<Chunk> cir) {
        if (callback != null && ChunkProvider26.defer(this.worldObj, x, z, callback)) {
            cir.setReturnValue(null);
        }
    }
}
