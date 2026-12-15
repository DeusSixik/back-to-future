package com.futureold.mixins.early.waterlog;

import net.minecraft.block.Block;
import net.minecraft.item.ItemGlassBottle;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.futureold.waterlog.LiquidHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** A glass bottle fills from a waterlogged block as from water (BottleItem looks at the fluid of the cell). */
@Mixin(ItemGlassBottle.class)
public abstract class MixinItemGlassBottle {

    @WrapOperation(
        method = "onItemRightClick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block futureold$wlWater(World world, int x, int y, int z, Operation<Block> original) {
        Block water = LiquidHooks.waterAt(world, x, y, z);
        return water != null ? water : original.call(world, x, y, z);
    }
}
