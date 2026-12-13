package com.futureold.mixins.early.client;

import java.util.Random;

import net.minecraft.block.BlockFurnace;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.FutureOld;

/** FurnaceBlock.animateTick: a lit furnace crackles, one display tick in ten (1.7.10's is silent). */
@Mixin(BlockFurnace.class)
public abstract class MixinBlockFurnaceSounds {

    @Shadow
    @Final
    private boolean field_149932_b;

    @Inject(method = "randomDisplayTick", at = @At("HEAD"))
    private void futureold$crackle(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (this.field_149932_b && random.nextDouble() < 0.1D) {
            world.playSound(x + 0.5D, y, z + 0.5D, FutureOld.MOD_ID + ":block.furnace.fire_crackle", 1.0F, 1.0F, false);
        }
    }
}
