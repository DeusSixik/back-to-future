package com.futureold.mixins.early.pointbiome;

import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). Rain and snow fill what is under them, at the height they fall to. */
@Mixin(WorldServer.class)
public abstract class MixinWorldServerBiomeAt {

    @Redirect(
        method = "func_147456_g",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"),
        require = 0)
    private BiomeGenBase futureold$rain(WorldServer world, int x, int z) {
        return Biomes3D.point(world, x, world.getPrecipitationHeight(x, z), z);
    }
}
