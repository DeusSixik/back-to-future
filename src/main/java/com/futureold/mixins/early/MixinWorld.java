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
 * <p>
 * The chunks ticked (random ticks, weather, their light) as 26.3's: within its simulation distance of a player (12, its
 * default; 1.7.10 ticks every chunk within the view distance, 65×65 at 32), and only a chunk whose neighbours are
 * loaded, two chunks out (26.3 ticks a chunk whose neighbours are; 1.7.10's first light of a chunk needs blocks 17 out
 * of every column: short of them it started again every tick). A block at the edge of a ticked chunk (grass spreading,
 * a fluid flowing) asked for a neighbour not loaded yet, which the server then made on its thread (ExtendedHeight makes
 * a player's new chunks in its workers).
 */
@Mixin(World.class)
public abstract class MixinWorld {

    @org.spongepowered.asm.mixin.Shadow
    protected java.util.Set activeChunkSet;

    @org.spongepowered.asm.mixin.Shadow
    protected net.minecraft.world.chunk.IChunkProvider chunkProvider;

    @org.spongepowered.asm.mixin.Shadow
    public boolean isRemote;

    @Inject(method = "setActivePlayerChunksAndCheckLight", at = @At("RETURN"))
    private void futureold$tickingChunks(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (this.isRemote) {
            return;
        }
        java.util.List<?> players = ((World) (Object) this).playerEntities;
        int[] px = new int[players.size()];
        int[] pz = new int[players.size()];
        for (int i = 0; i < px.length; i++) {
            net.minecraft.entity.Entity p = (net.minecraft.entity.Entity) players.get(i);
            px[i] = MathHelper.floor_double(p.posX) >> 4;
            pz[i] = MathHelper.floor_double(p.posZ) >> 4;
        }
        java.util.Set<?> forced = net.minecraftforge.common.ForgeChunkManager.getPersistentChunksFor((World) (Object) this).keySet();
        // one by one through remove(Object): Hodgepodge's set has an iterator that cannot remove, and gives one
        // pair it changes (copied here)
        java.util.List<net.minecraft.world.ChunkCoordIntPair> out = new java.util.ArrayList<>();
        for (Object o : this.activeChunkSet) {
            net.minecraft.world.ChunkCoordIntPair c = (net.minecraft.world.ChunkCoordIntPair) o;
            int cx = c.chunkXPos, cz = c.chunkZPos;
            boolean near = false;
            for (int i = 0; i < px.length && !near; i++) {
                near = Math.abs(cx - px[i]) <= SIMULATION_DISTANCE && Math.abs(cz - pz[i]) <= SIMULATION_DISTANCE;
            }
            near = near || forced.contains(c);
            boolean around = true;
            check: for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (!this.chunkProvider.chunkExists(cx + dx, cz + dz)) {
                        around = false;
                        break check;
                    }
                }
            }
            if (!near || !around) {
                out.add(new net.minecraft.world.ChunkCoordIntPair(cx, cz));
                if (around) {
                    // beyond the simulation distance only its light, as the tick of 1.7.10's chunk does it (its
                    // first light once, then the gaps its changes left): the land in view lit
                    this.chunkProvider.provideChunk(cx, cz).func_150804_b(false);
                }
            }
        }
        for (net.minecraft.world.ChunkCoordIntPair c : out) {
            this.activeChunkSet.remove(c);
        }
    }

    /** 26.3's option simulationDistance by default. */
    @org.spongepowered.asm.mixin.Unique
    private static final int SIMULATION_DISTANCE = 12;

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

    /**
     * The punch's sound: 26.4's destroying of fire (level event 2001, its sound type's breaking, block.fire.extinguish,
     * without particles), not 1.7.10's fizz (event 1004; 26.3's fire extinguish event).
     */
    @org.spongepowered.asm.mixin.injection.Redirect(
        method = "extinguishFire",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playAuxSFXAtEntity(Lnet/minecraft/entity/player/EntityPlayer;IIIII)V"))
    private void futureold$extinguishSound(World world, net.minecraft.entity.player.EntityPlayer player, int type, int x,
        int y, int z, int data) {
        world.playAuxSFXAtEntity(player, 2001, x, y, z,
            net.minecraft.block.Block.getIdFromBlock(world.getBlock(x, y, z)) + (world.getBlockMetadata(x, y, z) << 12));
    }
}
