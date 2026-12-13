package com.futureold.mixins.early.client;

import java.util.List;

import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;

/** The pumpkin's items: 26.3's uncarved pumpkin (damage 4), then the carved one (0), so NEI lists both. */
@Mixin(BlockPumpkin.class)
public abstract class MixinBlockPumpkinSubBlocks extends BlockDirectional {

    protected MixinBlockPumpkinSubBlocks(Material material) {
        super(material);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        if ((Object) this == Blocks.pumpkin) {
            list.add(new ItemStack(item, 1, 4));
        }
        list.add(new ItemStack(item, 1, 0));
    }
}
