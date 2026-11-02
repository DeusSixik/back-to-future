package com.futureold.mixins.early;

import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.block.BlockLightningRod;

/** A thunderstorm's lightning strikes the nearest lightning rod within 128 blocks instead (26.3's findLightningRod). */
@Mixin(WorldServer.class)
public abstract class MixinWorldServer {

    @Redirect(
        method = "func_147456_g",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/World;DDD)Lnet/minecraft/entity/effect/EntityLightningBolt;"))
    private EntityLightningBolt futureold$toRod(World world, double x, double y, double z) {
        EntityLightningBolt rod = BlockLightningRod.redirect(world, x, y, z);
        return rod != null ? rod : new EntityLightningBolt(world, x, y, z);
    }
}
