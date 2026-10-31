package com.futureold.block;

import java.util.List;

import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Walls, 16 per id; how they join is {@link Fences} (for every wall, by a mixin). */
public class BlockModWall extends BlockWall implements ModBlocks.HasVariants {

    private final Variants variants;

    BlockModWall(Spec.BlockSpec spec, Material material) {
        super(BlockModStairs.base(material));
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
        return this.variants.icon(meta, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        this.variants.subBlocks(item, list);
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return this.variants.hardness(world.getBlockMetadata(x, y, z));
    }

    @Override
    public float getExplosionResistance(Entity exploder, World world, int x, int y, int z, double ex, double ey,
        double ez) {
        return this.variants.resistance(world.getBlockMetadata(x, y, z));
    }

}
