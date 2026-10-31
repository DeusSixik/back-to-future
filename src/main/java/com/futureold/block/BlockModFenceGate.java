package com.futureold.block;

import net.minecraft.block.BlockFenceGate;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.futureold.FutureOld;
import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence gates, drawn with their own planks (vanilla's always show oak). */
public class BlockModFenceGate extends BlockFenceGate {

    private final String tex;

    BlockModFenceGate(Spec.BlockSpec spec) {
        this.tex = Variants.sprites(spec.variants.get(0))[0];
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

}
