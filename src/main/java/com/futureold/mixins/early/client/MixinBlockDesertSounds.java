package com.futureold.mixins.early.client;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.AmbientSounds26;

/**
 * The display ticks of 1.7.10's sand and dead bush, which keep Block's: their desert sounds of 26.3 (SandBlock,
 * DryVegetationBlock.animateTick; client/AmbientSounds26). Red sand is sand's meta 1.
 */
@Mixin(Block.class)
public abstract class MixinBlockDesertSounds {

    @Inject(method = "randomDisplayTick", at = @At("HEAD"))
    private void futureold$desert(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        Object self = this;
        if (self == Blocks.sand) {
            AmbientSounds26.sand(world, x, y, z, random);
        } else if (self == Blocks.deadbush) {
            AmbientSounds26.deadBush(world, x, y, z, random);
        }
    }
}
