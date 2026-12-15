package com.futureold.mixins.early.client.pointbiome;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). Rain and snow drawn and their splashes, at the height they fall to. */
@Mixin(EntityRenderer.class)
public abstract class MixinRainBiomeAt {

    @Redirect(
        method = { "addRainParticles", "renderRainSnow" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/WorldClient;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"),
        require = 0)
    private BiomeGenBase futureold$rain(WorldClient world, int x, int z) {
        return Biomes3D.point(world, x, world.getPrecipitationHeight(x, z), z);
    }
}
