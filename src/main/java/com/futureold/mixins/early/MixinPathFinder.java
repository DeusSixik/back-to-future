package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.Monsters;

/**
 * Vanilla mobs' paths (1.7.10's PathFinder knows only the oak door) take the mod's doors that mobs open (26.3's
 * mob_interactable_doors: wooden and copper ones, Monsters.isMobDoor) for doors: a door the mob may pass is passable,
 * open or shut as its metadata says (vanilla's door reads only that).
 */
@Mixin(PathFinder.class)
public abstract class MixinPathFinder {

    @Redirect(
        method = "func_82565_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;",
            ordinal = 0))
    private static Block futureold$mobDoors(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        return b != Blocks.wooden_door && Monsters.isMobDoor(world, x, y, z) ? Blocks.wooden_door : b;
    }
}
