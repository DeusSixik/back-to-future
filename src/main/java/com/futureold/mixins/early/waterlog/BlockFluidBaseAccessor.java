package com.futureold.mixins.early.waterlog;

import net.minecraftforge.fluids.BlockFluidBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BlockFluidBase.class, remap = false)
public interface BlockFluidBaseAccessor {

    /** -1: the fluid flows down, 1: up (gases). */
    @Accessor("densityDir")
    int futureold$wlDensityDir();

    @Accessor("quantaPerBlock")
    int futureold$wlQuantaPerBlock();
}
