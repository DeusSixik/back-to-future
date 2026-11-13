package com.futureold.mixins.early;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Blocks a piston moves collide where they are drawn: their box lies back toward where they came from, a block out of
 * their own place, which 1.7.10 does not look at (26.3 looks a block beyond the entity's box). So what stands on a
 * moving flying machine does not fall through it. Boats and a happy ghast are stood on, and lava by a strider
 * (EntityStrider.addCollision: LiquidBlock.getCollisionShape of canStandOnFluid).
 */
@Mixin(World.class)
public abstract class MixinWorld {

    @Inject(method = "getCollidingBoundingBoxes", at = @At("RETURN"))
    private void futureold$moving(Entity entity, AxisAlignedBB box, CallbackInfoReturnable<List<AxisAlignedBB>> cir) {
        World world = (World) (Object) this;
        List<AxisAlignedBB> list = cir.getReturnValue();
        com.futureold.entity.EntityModBoat.addCollision(world, entity, box, list);
        com.futureold.entity.EntityHappyGhast.addCollision(world, entity, box, list);
        com.futureold.entity.EntityStrider.addCollision(world, entity, box, list);
        int x0 = MathHelper.floor_double(box.minX);
        int x1 = MathHelper.floor_double(box.maxX + 1.0D);
        int y0 = MathHelper.floor_double(box.minY);
        int y1 = MathHelper.floor_double(box.maxY + 1.0D);
        int z0 = MathHelper.floor_double(box.minZ);
        int z1 = MathHelper.floor_double(box.maxZ + 1.0D);
        for (int x = x0 - 1; x <= x1; x++) {
            for (int z = z0 - 1; z <= z1; z++) {
                for (int y = y0 - 2; y <= y1; y++) {
                    // Vanilla's cells: x0 <= x < x1, z0 <= z < z1, y0 - 1 <= y < y1
                    if (x >= x0 && x < x1 && z >= z0 && z < z1 && y >= y0 - 1 && y < y1) {
                        continue;
                    }
                    if (world.getBlock(x, y, z) == Blocks.piston_extension) {
                        Blocks.piston_extension.addCollisionBoxesToList(world, x, y, z, box, list, entity);
                    }
                }
            }
        }
    }

    /** A punch puts soul fire out as fire (26.3's BaseFireBlock both are). */
    @org.spongepowered.asm.mixin.injection.Redirect(
        method = "extinguishFire",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private net.minecraft.block.Block futureold$soulFire(World world, int x, int y, int z) {
        net.minecraft.block.Block b = world.getBlock(x, y, z);
        return b instanceof com.futureold.block.BlockSoulFire ? Blocks.fire : b;
    }
}
