package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.futureold.FutureOld;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The item of a block id holding several 26.3 blocks: the damage is the variant's meta, the name its own. */
public class ItemBlockVariants extends ItemBlock {

    private final Variants variants;

    public ItemBlockVariants(Block block) {
        super(block);
        this.variants = ((ModBlocks.HasVariants) block).variants();
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    /** The variant's sprite (vanilla's is always the first variant's). */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.field_150939_a.getIcon(1, damage);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "tile." + FutureOld.MOD_ID + "." + this.variants.get(stack.getItemDamage()).id;
    }

}
