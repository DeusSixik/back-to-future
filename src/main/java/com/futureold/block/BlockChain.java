package com.futureold.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Chains: two crossed strips along an axis (meta: Y 0, X 1, Z 2), drawn by the client; the item is flat. */
public class BlockChain extends Block {

    /** Render type of the client's renderer (set by the client). */
    public static int renderType = -1;

    private final String tex;
    private final String item;

    BlockChain(Spec.BlockSpec spec, Material material) {
        super(material);
        Spec.VariantSpec v = spec.variants.get(0);
        this.tex = Variants.sprites(v)[0];
        this.item = v.item;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(FutureOld.MOD_ID + ":" + this.tex);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.blockIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return FutureOld.MOD_ID + ":" + this.item;
    }

    @Override
    public int getRenderType() {
        return renderType;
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
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hx, float hy, float hz, int meta) {
        return side < 2 ? 0 : side < 4 ? 2 : 1;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float lo = 6.5F / 16.0F;
        float hi = 9.5F / 16.0F;
        switch (world.getBlockMetadata(x, y, z)) {
            case 1:
                setBlockBounds(0.0F, lo, lo, 1.0F, hi, hi);
                break;
            case 2:
                setBlockBounds(lo, lo, 0.0F, hi, hi, 1.0F);
                break;
            default:
                setBlockBounds(lo, 0.0F, lo, hi, 1.0F, hi);
                break;
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(6.5F / 16.0F, 0.0F, 6.5F / 16.0F, 9.5F / 16.0F, 1.0F, 9.5F / 16.0F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        Copper.randomTick(world, x, y, z, random);
    }

}
