package com.futureold.mixins.early.pointbiome;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). The flowers of bone meal. */
@Mixin(BiomeGenBase.class)
public abstract class MixinPlantFlowerBiomeAt {

    @Redirect(
        method = "plantFlower",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;",
            remap = true),
        remap = false,
        require = 0)
    private BiomeGenBase futureold$flowers(World access, int x, int z, World world, Random rand, int bx, int y) {
        return Biomes3D.point(access, x, y, z);
    }
}
