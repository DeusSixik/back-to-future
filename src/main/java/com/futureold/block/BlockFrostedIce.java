package com.futureold.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 26.3's frosted ice (FrostedIceBlock over IceBlock), which Frost Walker lays on water (item/FrostWalker): ice of age 0
 * to 3 (the meta), slippery 0.98, its own sound (26.4's), strength 0.5, dimming the light by 1, no item and nothing
 * dropped (its loot table is empty). It melts by scheduled ticks, not random ones:
 * <ul>
 * <li>placed, a tick in 60 to 120; on a tick, 1 time in 3 or with fewer than 4 frosted ice neighbours, if the light (in
 * the End the block light only, else the brighter of the block and the sky's) is over 11 - age - 1, it ages by one (at
 * age 3 it melts) - and once it melted, each frosted ice neighbour ages too, those that do not melt ticking again in 20
 * to 40; else a tick in 20 to 40; aging is a block change vibration (26.4's CrackingIceBlock.slightlyMelt);</li>
 * <li>a frosted ice block gone (neighborChanged of a neighbour that was frosted ice: {@link #breakBlock}, as 1.7.10
 * tells its neighbours the new block, not the old one), each frosted ice neighbour with fewer than 2 such neighbours
 * melts;</li>
 * <li>melting (IceBlock.melt): its block_destroy game event, then water (air in the Nether, where water evaporates);
 * </li>
 * <li>broken by a player (IceBlock.playerDestroy): without Silk Touch water where the block under it blocks motion or is
 * a liquid (ice_melts_when_destroyed_above), air in the Nether.</li>
 * </ul>
 * Only polar bears spawn on it (isValidSpawn); 1.7.10 does not say which creature asks, so none does. Its ambient sound
 * over water (26.4's IceBlock.animateTick) is MixinBlockDesertSounds'.
 */
public class BlockFrostedIce extends BlockIce implements ModBlocks.HasVariants {

    private final Variants variants;

    BlockFrostedIce(Spec.BlockSpec spec) {
        super();
        this.variants = new Variants(spec);
    }

    @Override
    public Variants variants() {
        return this.variants;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.variants.registerIcons(register);
    }

    /** frosted_ice_<age>. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.variants.icon(0, Math.min(meta & 3, 3));
    }

    /** 26.4's IceBlock.skipRendering: no face against face_occluding_ice_blocks (ice, brittle ice, frosted ice). */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        Block b = world.getBlock(x, y, z);
        if (b == Blocks.ice || b instanceof BlockBrittleIce || b instanceof BlockFrostedIce) {
            return false;
        }
        return super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, nextInt(world.rand, 60, 120));
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) {
            return;
        }
        if (random.nextInt(3) == 0 || fewerNeighboursThan(world, x, y, z, 4)) {
            int age = world.getBlockMetadata(x, y, z) & 3;
            int brightness = world.provider.dimensionId == 1 ? world.getSavedLightValue(EnumSkyBlock.Block, x, y, z)
                : world.getBlockLightValue(x, y, z);
            if (brightness > 11 - age - getLightOpacity() && slightlyMelt(world, x, y, z)) {
                for (int side = 0; side < 6; side++) {
                    int nx = x + Facing.offsetsXForSide[side];
                    int ny = y + Facing.offsetsYForSide[side];
                    int nz = z + Facing.offsetsZForSide[side];
                    if (world.getBlock(nx, ny, nz) == this && !slightlyMelt(world, nx, ny, nz)) {
                        world.scheduleBlockUpdate(nx, ny, nz, this, nextInt(random, 20, 40));
                    }
                }
                return;
            }
        }
        world.scheduleBlockUpdate(x, y, z, this, nextInt(random, 20, 40));
    }

    /** Ages by one, with a block change vibration; at age 3 melts instead (true). */
    private boolean slightlyMelt(World world, int x, int y, int z) {
        int age = world.getBlockMetadata(x, y, z) & 3;
        if (age < 3) {
            world.setBlockMetadataWithNotify(x, y, z, age + 1, 2);
            Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, 11, null);
            return false;
        }
        melt(world, x, y, z);
        return true;
    }

    /** IceBlock.melt: a block destroy vibration, then water (and its neighbour update), or air in the Nether. */
    private void melt(World world, int x, int y, int z) {
        Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, 12, null);
        if (world.provider.isHellWorld) {
            world.setBlockToAir(x, y, z);
            return;
        }
        world.setBlock(x, y, z, Blocks.water);
        world.notifyBlockOfNeighborChange(x, y, z, Blocks.water);
    }

    /** neighborChanged of the neighbours of a frosted ice block that is gone: those with fewer than 2 such melt. */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        if (world.isRemote) {
            return;
        }
        for (int side = 0; side < 6; side++) {
            int nx = x + Facing.offsetsXForSide[side];
            int ny = y + Facing.offsetsYForSide[side];
            int nz = z + Facing.offsetsZForSide[side];
            if (world.getBlock(nx, ny, nz) == this && fewerNeighboursThan(world, nx, ny, nz, 2)) {
                melt(world, nx, ny, nz);
            }
        }
    }

    private boolean fewerNeighboursThan(IBlockAccess world, int x, int y, int z, int limit) {
        int n = 0;
        for (int side = 0; side < 6; side++) {
            if (world.getBlock(x + Facing.offsetsXForSide[side], y + Facing.offsetsYForSide[side],
                z + Facing.offsetsZForSide[side]) == this && ++n >= limit) {
                return false;
            }
        }
        return true;
    }

    /** IceBlock.playerDestroy with no loot. */
    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(this)], 1);
        player.addExhaustion(0.025F);
        if (EnchantmentHelper.getSilkTouchModifier(player)) {
            return;
        }
        if (world.provider.isHellWorld) {
            world.setBlockToAir(x, y, z);
            return;
        }
        Material below = world.getBlock(x, y - 1, z)
            .getMaterial();
        if (below.blocksMovement() || below.isLiquid()) {
            world.setBlock(x, y, z, Blocks.water);
        }
    }

    @Override
    public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
        return false;
    }

    /** Mth.nextInt. */
    private static int nextInt(Random random, int min, int max) {
        return min >= max ? min : random.nextInt(max - min + 1) + min;
    }
}
