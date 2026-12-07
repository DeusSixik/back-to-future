package com.futureold.mixins.early.client;

import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.client.BiomeFog;

/** The fog's color by 26.3's biomes in a world "Default (26.3)" (client/BiomeFog). */
@Mixin(World.class)
public abstract class MixinWorldBiomeFog {

    @Inject(method = "getFogColor", at = @At("HEAD"), cancellable = true)
    private void futureold$biomeFog(float partial, CallbackInfoReturnable<Vec3> cir) {
        Vec3 c = BiomeFog.fogColor((World) (Object) this, partial);
        if (c != null) {
            cir.setReturnValue(c);
        }
    }
}
