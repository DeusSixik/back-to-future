package com.futureold.mixins.early;

import net.minecraft.world.World;
import net.minecraftforge.common.chunkio.ChunkIOExecutor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.worldgen.platform.ChunkProvider26;

/** A player gone from a chunk still waited for (MixinChunkProviderServerAsync26) does not wait for it any more. */
@Mixin(value = ChunkIOExecutor.class, remap = false)
public abstract class MixinChunkIOExecutor26 {

    @Inject(method = "dropQueuedChunkLoad", at = @At("HEAD"))
    private static void futureold$drop(World world, int x, int z, Runnable callback, CallbackInfo ci) {
        ChunkProvider26.drop(world, x, z, callback);
    }
}
