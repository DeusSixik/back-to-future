package com.futureold.mixins.early.client.waterlog;

import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.waterlog.client.ClientIndex;

/**
 * Beddium meshing (and the meshing tasks of FalseTweaks, which extend it, threaded ones included): Beddium replaces
 * the vanilla {@code WorldRenderer}, so the fluid of a waterlogged cell is given through its own hook. For each block
 * it renders the fluid of {@code getFluidBlock} in the fluid's pass, before the block, through the same
 * {@code RenderBlocks}. A fluid from another mod (Fluidlogged) wins. Runs on the meshing threads and, for blocks
 * that are not thread-safe, on the client thread; reads only {@link ClientIndex}.
 */
@Pseudo
@Mixin(targets = "com.ventooth.beddium.api.task.SimpleChunkBuilderMeshingTask", remap = false)
public abstract class MixinBeddiumWaterlog {

    @Inject(method = "getFluidBlock", at = @At("RETURN"), cancellable = true, require = 1)
    private void futureold$wlFluidBlock(int x, int y, int z, CallbackInfoReturnable<Block> cir) {
        if (cir.getReturnValue() == null) {
            Block fluid = ClientIndex.fluidBlockAt(x, y, z);
            if (fluid != null) {
                cir.setReturnValue(fluid);
            }
        }
    }
}
