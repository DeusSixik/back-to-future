package com.futureold.mixins.early;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.worldgen.platform.PlayerSpawn26;

/** A player appears in a world "Default (26.3)" where 26.3's PlayerSpawnFinder puts it (worldgen/platform/PlayerSpawn26). */
@Mixin(WorldProvider.class)
public abstract class MixinWorldProvider {

    @Inject(method = "getRandomizedSpawnPoint", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$spawn26(CallbackInfoReturnable<ChunkCoordinates> cir) {
        ChunkCoordinates spawn = PlayerSpawn26.find((WorldProvider) (Object) this);
        if (spawn != null) {
            cir.setReturnValue(spawn);
        }
    }
}
