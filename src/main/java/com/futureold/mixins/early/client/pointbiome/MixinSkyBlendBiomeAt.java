package com.futureold.mixins.early.client.pointbiome;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.ForgeHooksClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). The sky's color at the camera; Forge keeps it by x and z, here by y too. */
@Mixin(value = ForgeHooksClient.class, remap = false)
public abstract class MixinSkyBlendBiomeAt {

    @Shadow
    private static boolean skyInit;

    @Unique
    private static int futureold$lastY = Integer.MIN_VALUE;

    @Inject(method = "getSkyBlendColour", at = @At("HEAD"), require = 0)
    private static void futureold$dropCacheOnHeight(World world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        if (y != futureold$lastY && Biomes3D.has26(world)) {
            skyInit = false;
        }
        futureold$lastY = y;
    }

    @Redirect(
        method = "getSkyBlendColour",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;",
            remap = true),
        require = 0)
    private static BiomeGenBase futureold$sky(World access, int x, int z, World world, int px, int y) {
        return Biomes3D.point(access, x, y, z);
    }
}
