package com.futureold.mixins.early.waterlog;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDragonEgg;
import net.minecraft.block.material.Material;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** A dragon egg teleports into water too, and is waterlogged there by a source (MoreWaterlogging's). */
@Mixin(BlockDragonEgg.class)
public abstract class MixinBlockDragonEgg {

    @WrapOperation(
        method = "func_150019_m",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/Block;blockMaterial:Lnet/minecraft/block/material/Material;",
            opcode = Opcodes.GETFIELD))
    private Material futureold$wlIntoWater(Block block, Operation<Material> original) {
        Material m = original.call(block);
        return m == Material.water ? Material.air : m;
    }
}
