package com.futureold.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.futureold.content.Refs;
import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Full blocks that fall like sand (concrete powder), up to 16 per id. */
public class BlockFallingCube extends BlockFalling implements ModBlocks.HasVariants {

    private final Variants variants;

    BlockFallingCube(Spec.BlockSpec spec) {
        super(ModBlocks.material(spec.material));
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

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.variants.icon(meta, side);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        this.variants.subBlocks(item, list);
    }

    @Override
    public int damageDropped(int meta) {
        return this.variants.itemMeta(meta);
    }

    /** 26.3's ConcretePowderBlock: next to water it sets into concrete (set there, landing there, or reached). */
    private void harden(World world, int x, int y, int z) {
        String concrete = this.variants.get(world.getBlockMetadata(x, y, z)).concrete;
        if (!world.isRemote && concrete != null && Water.touches(world, x, y, z)) {
            world.setBlock(x, y, z, Refs.block(concrete), Refs.meta(concrete), 3);
        }
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        harden(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        super.onNeighborBlockChange(world, x, y, z, neighbor);
        harden(world, x, y, z);
    }

    @Override
    public void func_149828_a(World world, int x, int y, int z, int meta) {
        harden(world, x, y, z);
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return this.variants.hardness(world.getBlockMetadata(x, y, z));
    }

}
