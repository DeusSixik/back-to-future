package com.futureold.mixins.early.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fire and soul fire have no terrain particles (26.4's noTerrainParticles): their destroying (level event 2001, which
 * 26.4 plays for them, sounding block.fire.extinguish) shows no pieces. Forge's hook, not remapped.
 */
@Mixin(Block.class)
public abstract class MixinBlockFireParticles {

    @Inject(method = "addDestroyEffects", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$noParticles(World world, int x, int y, int z, int meta, EffectRenderer renderer,
        CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof BlockFire) {
            cir.setReturnValue(true);
        }
    }
}
