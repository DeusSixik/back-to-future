package com.futureold.mixins.early.client.pointbiome;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.GuiIngameForge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.worldgen.platform.Biomes3D;

/** 26.4's biome at a point without ExtendedHeight (compat/MixinPlugin; with it these are its own). F3's biome, at the player's feet. */
@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinF3BiomeAt {

    @Redirect(
        method = "renderHUDText",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/Chunk;getBiomeGenForWorldCoords(IILnet/minecraft/world/biome/WorldChunkManager;)Lnet/minecraft/world/biome/BiomeGenBase;",
            remap = true),
        require = 0)
    private BiomeGenBase futureold$f3(Chunk chunk, int lx, int lz, WorldChunkManager manager) {
        BiomeGenBase column = chunk.getBiomeGenForWorldCoords(lx, lz, manager);
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            return column;
        }
        BiomeGenBase b = Biomes3D.at(
            mc.theWorld,
            chunk.xPosition * 16 + lx,
            MathHelper.floor_double(mc.thePlayer.boundingBox.minY),
            chunk.zPosition * 16 + lz);
        return b != null ? b : column;
    }
}
