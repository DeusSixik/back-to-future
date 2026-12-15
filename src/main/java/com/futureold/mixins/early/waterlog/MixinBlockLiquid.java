package com.futureold.mixins.early.waterlog;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.waterlog.LiquidHooks;

/** Lava hardens next to waterlogged blocks as next to water (minecraft.wiki: they make cobblestone and obsidian). */
@Mixin(BlockLiquid.class)
public abstract class MixinBlockLiquid extends Block {

    protected MixinBlockLiquid(Material material) {
        super(material);
    }

    /** The fizz and smoke of hardening lava. */
    @Shadow
    protected abstract void func_149799_m(World world, int x, int y, int z);

    /** {@code func_149805_n}: the hardening check of lava, run when it is added and when a neighbour changes. */
    @Inject(method = "func_149805_n", at = @At("HEAD"), cancellable = true, require = 1)
    private void futureold$wlHarden(World world, int x, int y, int z, CallbackInfo ci) {
        if (this.blockMaterial == Material.lava && !world.isRemote
            && world.getBlock(x, y, z) == this
            && LiquidHooks.hardenLava(world, x, y, z)) {
            this.func_149799_m(world, x, y, z);
            ci.cancel();
        }
    }
}
