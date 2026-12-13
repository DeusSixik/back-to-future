package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import com.futureold.FutureOld;

/**
 * 26.3's sounds of doors, trapdoors and fence gates (BlockSetType, WoodType): each set its own open and close. 1.7.10
 * plays event 1003 for all of them, and its client picks random.door_open or door_close at random. The world tells,
 * when 1003 is played with no data, whether the block is now open (1) or shut (2) ({@code MixinWorldOpenSounds}: every
 * caller toggles the block first), and the client plays the sound of the block's set by that
 * ({@code client/EffectParticles}).
 */
public final class OpenSounds {

    public static final int EVENT = 1003;
    public static final int OPEN = 1;
    public static final int CLOSED = 2;

    private OpenSounds() {}

    /** The data of event 1003 at a door, trapdoor or gate just toggled: OPEN, CLOSED, or 0 for another block. */
    public static int data(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        boolean open;
        if (b instanceof BlockDoor) {
            open = ((BlockDoor) b).func_150015_f(world, x, y, z);
        } else if (b instanceof BlockTrapDoor) {
            open = BlockTrapDoor.func_150118_d(meta);
        } else if (b instanceof BlockFenceGate) {
            open = BlockFenceGate.isFenceGateOpen(meta);
        } else {
            return 0;
        }
        return open ? OPEN : CLOSED;
    }

    /**
     * The event of the block there for opening or closing, or null when it is none of these (broken meanwhile): then
     * 1.7.10's.
     */
    public static String sound(World world, int x, int y, int z, boolean open) {
        Block b = world.getBlock(x, y, z);
        String set;
        if (b instanceof BlockDoor) {
            set = setOf(b, "door");
        } else if (b instanceof BlockTrapDoor) {
            set = setOf(b, "trapdoor");
        } else if (b instanceof BlockFenceGate) {
            set = setOf(b, "fence_gate");
        } else {
            return null;
        }
        if (set.equals("wooden_door")) {
            // 1.7.10's door sounds are 26.3's wooden door's (vanilla_pack)
            return open ? "random.door_open" : "random.door_close";
        }
        return FutureOld.MOD_ID + ":block." + set + (open ? ".open" : ".close");
    }

    /** BlockSetType / WoodType of the block: wooden_door, iron_trapdoor, cherry_wood_fence_gate, copper_door... */
    private static String setOf(Block b, String kind) {
        String name = String.valueOf(Block.blockRegistry.getNameForObject(b));
        if (name.contains("copper")) {
            return "copper_" + kind;
        }
        if (b.getMaterial() == Material.iron && !kind.equals("fence_gate")) {
            return "iron_" + kind;
        }
        String wood;
        if (name.contains("bamboo")) {
            wood = "bamboo_wood_";
        } else if (name.contains("cherry")) {
            wood = "cherry_wood_";
        } else if (name.contains("crimson") || name.contains("warped")) {
            wood = "nether_wood_";
        } else {
            return kind.equals("fence_gate") ? "fence_gate" : "wooden_" + kind;
        }
        return wood + kind;
    }
}
