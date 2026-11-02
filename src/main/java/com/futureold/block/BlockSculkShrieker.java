package com.futureold.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The sculk shrieker, as 26.3's: it shrieks for 90 ticks (its sound, rings of particles rising) when a sculk sensor
 * within 8 blocks clicks at a vibration a player made, or a player steps on it. 1.7.10 has no warden and no darkness:
 * the shriekers here never summon (meta 1, can_summon, kept for its look), meta 2 shrieking.
 */
public class BlockSculkShrieker extends Block implements BakedModels.Holder, ITileEntityProvider {

    static final int SHRIEKING = 2;

    private final String name;

    BlockSculkShrieker(Spec.BlockSpec spec, Material material) {
        super(material);
        this.name = spec.name;
        setBlockBounds(0, 0, 0, 1, 0.5F, 1);
    }

    @Override
    public String modelName() {
        return this.name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        BakedModels.registerIcons(register);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return BakedModels.particle(this.name);
    }

    @Override
    public int getRenderType() {
        return BakedModels.renderType;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0, 0, 0, 1, 0.5F, 1);
    }

    /** The shriekers within 8 blocks of a clicking sensor hear it, when a player made the vibration. */
    static void hear(World world, int x, int y, int z, Entity source) {
        if (!(source instanceof EntityPlayer)) {
            return;
        }
        for (Object o : new java.util.ArrayList<Object>(world.loadedTileEntityList)) {
            if (o instanceof Tile) {
                Tile t = (Tile) o;
                double dx = t.xCoord - x;
                double dy = t.yCoord - y;
                double dz = t.zCoord - z;
                if (dx * dx + dy * dy + dz * dz <= 64.0D) {
                    shriek(world, t.xCoord, t.yCoord, t.zCoord);
                }
            }
        }
    }

    static void shriek(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (!(b instanceof BlockSculkShrieker) || (meta & SHRIEKING) != 0) {
            return;
        }
        world.setBlockMetadataWithNotify(x, y, z, meta | SHRIEKING, 2);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            FutureOld.MOD_ID + ":block.sculk_shrieker.shriek",
            2.0F,
            0.6F + world.rand.nextFloat() * 0.4F);
        // The rings: a block event the clients see
        world.addBlockEvent(x, y, z, b, 1, 0);
        world.scheduleBlockUpdate(x, y, z, b, 90);
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int data) {
        if (id == 1) {
            if (world.isRemote) {
                FutureOld.proxy.shriek(world, x, y, z);
            }
            return true;
        }
        return super.onBlockEventReceived(world, x, y, z, id, data);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & SHRIEKING) != 0) {
            world.setBlockMetadataWithNotify(x, y, z, meta & ~SHRIEKING, 2);
        }
    }

    /** A player stepping on it (not sneaking). */
    @Override
    public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityPlayer && !entity.isSneaking()) {
            shriek(world, x, y, z);
        }
    }

    // ------------------------------------------------------------------ drops: silk touch only, 5 experience

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public int getExpDrop(IBlockAccess world, int meta, int fortune) {
        return 5;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return 0;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new Tile();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    /** Marks a shrieker among the world's loaded tiles, so that clicking sensors find it. */
    public static class Tile extends TileEntity {

        /** Updated (doing nothing) so that 1.7.10 keeps it in loadedTileEntityList, where it is looked for. */
        @Override
        public boolean canUpdate() {
            return true;
        }
    }

}
