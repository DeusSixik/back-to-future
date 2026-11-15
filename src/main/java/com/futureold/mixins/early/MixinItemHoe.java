package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.futureold.item.Hoes;

/** 26.3's hoes as tools (item/Hoes): enchantable as their material, fast on mineable/hoe, worn by mining. */
@Mixin(ItemHoe.class)
public abstract class MixinItemHoe extends Item {

    @Shadow
    protected Item.ToolMaterial theToolMaterial;

    @Override
    public int getItemEnchantability() {
        return this.theToolMaterial.getEnchantability();
    }

    @Override
    public float getDigSpeed(ItemStack stack, Block block, int meta) {
        return Hoes.digSpeed(this.theToolMaterial, block, meta);
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z,
        EntityLivingBase by) {
        Hoes.mined(stack, world, block, x, y, z, by);
        return true;
    }
}
