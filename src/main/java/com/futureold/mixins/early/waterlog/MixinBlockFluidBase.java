package com.futureold.mixins.early.waterlog;

import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.waterlog.LiquidHooks;

/** Forge fluids do not displace (flow into) blocks that hold a fluid, or could. */
@Mixin(value = BlockFluidBase.class, remap = false)
public abstract class MixinBlockFluidBase {

    @Inject(method = "canDisplace", at = @At("HEAD"), cancellable = true, require = 1)
    private void futureold$wlCanDisplace(IBlockAccess access, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (access instanceof World && LiquidHooks.blocksFlow((World) access, x, y, z)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "displaceIfPossible", at = @At("HEAD"), cancellable = true, require = 1)
    private void futureold$wlDisplace(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (LiquidHooks.blocksFlow(world, x, y, z)) {
            cir.setReturnValue(false);
        }
    }
}
