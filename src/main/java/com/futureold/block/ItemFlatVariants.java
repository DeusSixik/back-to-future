package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The item of a block id with several 26.3 blocks whose items are drawn flat, each with its own sprite. */
public class ItemFlatVariants extends ItemBlockVariants {

    private final Variants variants;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemFlatVariants(Block block) {
        super(block);
        this.variants = ((ModBlocks.HasVariants) block).variants();
    }

    /** From the items' sheet, not the blocks' (which would draw the block's model). */
    @Override
    @SideOnly(Side.CLIENT)
    public int getSpriteNumber() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[16];
        for (int meta = 0; meta < 16; meta++) {
            Spec.VariantSpec v = this.variants.get(meta);
            if (this.icons[this.variants.index(meta)] == null) {
                this.icons[this.variants.index(meta)] = register.registerIcon(FutureOld.MOD_ID + ":" + v.item);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[this.variants.index(damage)];
    }

}
