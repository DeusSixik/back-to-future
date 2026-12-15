package com.futureold.mixins.early.pointbiome;

import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). Humidity: fire burns out. */
@Mixin(WorldProvider.class)
public abstract class MixinWorldProviderBiomeAt {

    @Redirect(
        method = "isBlockHighHumidity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;",
            remap = true),
        remap = false,
        require = 0)
    private BiomeGenBase futureold$humidity(World world, int x, int z, int bx, int y) {
        return Biomes3D.point(world, x, y, z);
    }
}
