package com.futureold.block;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Banners of every color, as 26.3's: standing ({@code banner}, one id per color, meta the turn of 16) or on a wall
 * ({@code wall_banner}, 4 colors per id: variant << 2 | facing south, west, north, east). Drawn by the client
 * (BannerRender) from an empty tile; no patterns (they come with the loom).
 */
public class BlockBanner extends BlockContainer implements ModBlocks.HasVariants {

    /** The items of the banners, by color. */
    static final Map<String, Item> ITEMS = new HashMap<>();
    /** 26.3's DyeColor texture colors (the flag's tint), white to black. */
    public static final int[] COLORS = { 0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
        0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21 };
    private static final String[] DYES = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };

    private final Variants variants;
    final boolean wall;

    BlockBanner(Spec.BlockSpec spec, Material material) {
        super(material);
        this.variants = new Variants(spec);
        this.wall = spec.kind.equals("wall_banner");
    }

    @Override
    public Variants variants() {
        return this.variants;
    }

    public static Map<String, Item> itemsByColor() {
        return ITEMS;
    }

    public boolean isWall() {
        return this.wall;
    }

    public String color(int meta) {
        return this.variants.get(meta).special;
    }

    /** The flag's tint. */
    public int tint(int meta) {
        String c = color(meta);
        for (int i = 0; i < DYES.length; i++) {
            if (DYES[i].equals(c)) {
                return COLORS[i];
            }
        }
        return COLORS[0];
    }

    /** The way it faces, in degrees (0 south, 90 west). */
    public float yRot(int meta) {
        return this.wall ? (meta & 3) * 90.0F : (meta & 15) * 22.5F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.variants.registerIcons(register);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.variants.icon(meta, 0);
    }

    @Override
    public int getRenderType() {
        return -1;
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
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    /** 26.3's shapes: a post, or the cloth against the wall. */
    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float p = 1.0F / 16;
        if (!this.wall) {
            setBlockBounds(4 * p, 0.0F, 4 * p, 12 * p, 1.0F, 12 * p);
            return;
        }
        int[] d = BlockModSign.DIRS[world.getBlockMetadata(x, y, z) & 3];
        float x0 = d[0] < 0 ? 14 * p : 0;
        float x1 = d[0] > 0 ? 2 * p : 1;
        float z0 = d[1] < 0 ? 14 * p : 0;
        float z1 = d[1] > 0 ? 2 * p : 1;
        setBlockBounds(x0, 0.0F, z0, x1, 12.5F * p, z1);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new Tile();
    }

    private boolean canStay(World world, int x, int y, int z, int meta) {
        if (!this.wall) {
            return world.getBlock(x, y - 1, z)
                .getMaterial()
                .isSolid();
        }
        int[] d = BlockModSign.DIRS[meta & 3];
        return world.getBlock(x - d[0], y, z - d[1])
            .getMaterial()
            .isSolid();
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return false;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canStay(world, x, y, z, world.getBlockMetadata(x, y, z))) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return ITEMS.get(color(meta));
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return ITEMS.get(color(world.getBlockMetadata(x, y, z)));
    }

    /** For the renderer (patterns, when there is a loom). */
    public static class Tile extends TileEntity {

        @Override
        public boolean canUpdate() {
            return false;
        }
    }

    /** A banner of one color: on top of a block standing, turned to the placer, or on its side. */
    public static class ItemBanner extends Item {

        final String color;

        ItemBanner(String color) {
            this.color = color;
            setMaxStackSize(16);
            setTextureName(FutureOld.MOD_ID + ":" + color + "_banner");
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerIcons(IIconRegister register) {
            this.itemIcon = register.registerIcon("sign");
        }

        @Override
        public String getUnlocalizedName(ItemStack stack) {
            return getUnlocalizedName();
        }

        @Override
        public String getUnlocalizedName() {
            return ModBlocks.get(this.color + "_banner")
                .getUnlocalizedName();
        }

        public int tint() {
            return ((BlockBanner) ModBlocks.get(this.color + "_banner")).tint(0);
        }

        @Override
        public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hx, float hy, float hz) {
            if (side == 0 || !world.getBlock(x, y, z)
                .getMaterial()
                .isSolid()) {
                return false;
            }
            x += Facing.offsetsXForSide[side];
            y += Facing.offsetsYForSide[side];
            z += Facing.offsetsZForSide[side];
            if (!world.getBlock(x, y, z)
                .isReplaceable(world, x, y, z) || !player.canPlayerEdit(x, y, z, side, stack)) {
                return false;
            }
            Block block;
            int meta;
            if (side == 1) {
                block = ModBlocks.get(this.color + "_banner");
                meta = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
            } else {
                block = ModBlocks.get(this.color + "_wall_banner");
                int f = side == 2 ? 2 : side == 3 ? 0 : side == 4 ? 1 : 3;
                meta = ModBlocks.metaOf(this.color + "_wall_banner") | f;
            }
            if (world.isRemote) {
                return true;
            }
            world.setBlock(x, y, z, block, meta, 3);
            world.playSoundEffect(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                block.stepSound.func_150496_b(),
                (block.stepSound.getVolume() + 1.0F) / 2.0F,
                block.stepSound.getPitch() * 0.8F);
            stack.stackSize--;
            return true;
        }
    }

}
