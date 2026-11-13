package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityCopperGolem;

/**
 * CarvedPumpkinBlock.trySpawnGolem's copper golem (after the snow and iron golems, which 1.7.10 builds itself): a
 * pumpkin or jack o'lantern put next to a copper block builds one (EntityCopperGolem.trySpawnFromPumpkin). 1.7.10 turns
 * a placed pumpkin to face the player only after onBlockAdded (ItemBlock's onBlockPlacedBy), and the new copper chest
 * takes its facing: so the golem is built a tick later, by a scheduled tick, once the pumpkin faces its way.
 */
@Mixin(BlockPumpkin.class)
public abstract class MixinBlockPumpkin extends BlockDirectional {

    protected MixinBlockPumpkin(Material material) {
        super(material);
    }

    @Inject(method = "onBlockAdded", at = @At("TAIL"))
    private void futureold$copperGolem(World world, int x, int y, int z, CallbackInfo ci) {
        if (!world.isRemote && world.getBlock(x, y, z) == (Object) this
            && EntityCopperGolem.findPattern(world, x, y, z) != null) {
            world.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!world.isRemote) {
            EntityCopperGolem.trySpawnFromPumpkin(world, x, y, z);
        }
    }
}
