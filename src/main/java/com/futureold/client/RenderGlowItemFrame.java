package com.futureold.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.RenderItemInFrameEvent;

import com.futureold.FutureOld;
import com.futureold.entity.EntityGlowItemFrame;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The glow item frame: vanilla's renderer with the back of 26.3's glow_item_frame (the wood is birch planks in both);
 * its item at full light, a map at 15728850 (ItemFrameRenderer.getLightCoords: the lightmap's block 210, sky 240),
 * flat ones too (client/RenderFlatFrame draws them with this). The frame's own light is the entity's
 * (EntityGlowItemFrame.getBrightnessForRender).
 */
public final class RenderGlowItemFrame extends RenderItemFrame {

    @Override
    public void updateIcons(final IIconRegister register) {
        super.updateIcons(new IIconRegister() {

            @Override
            public IIcon registerIcon(String name) {
                return register
                    .registerIcon("itemframe_background".equals(name) ? FutureOld.MOD_ID + ":glow_item_frame" : name);
            }
        });
    }

    @SubscribeEvent
    public void onItemInFrame(RenderItemInFrameEvent event) {
        if (!EntityGlowItemFrame.isGlow(event.entityItemFrame)) {
            return;
        }
        ItemStack item = event.item;
        boolean map = item != null && item.getItem() == Items.filled_map;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, map ? 210.0F : 240.0F, 240.0F);
    }
}
