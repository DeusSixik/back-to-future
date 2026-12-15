package com.futureold.mixins.early.client.pointbiome;

import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockReed;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockVine;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). The blocks' colors (a chunk drawn reads the client's ChunkCache). */
@Mixin({ BlockLiquid.class, BlockGrass.class, BlockLeaves.class, BlockVine.class, BlockTallGrass.class,
    BlockDoublePlant.class, BlockReed.class })
public abstract class MixinBiomeColorsAt {

    @Redirect(
        method = "colorMultiplier",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/IBlockAccess;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"),
        require = 0)
    private BiomeGenBase futureold$colour(IBlockAccess access, int x, int z, IBlockAccess world, int bx, int y) {
        return Biomes3D.point(access, x, y, z);
    }
}
