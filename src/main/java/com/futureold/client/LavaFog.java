package com.futureold.client;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's LavaFogEnvironment in place of 1.7.10's (exponential, density 2): linear from 0.25 to 1 block, from 0 to 5
 * with Fire Resistance. Lava's comes before blindness's, as in 26.3's list. A cancelled event only sets the density,
 * so the mode and range are set here.
 */
public final class LavaFog {

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (event.block.getMaterial() != Material.lava) {
            return;
        }
        boolean resists = event.entity instanceof EntityLivingBase
            && ((EntityLivingBase) event.entity).isPotionActive(Potion.fireResistance);
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, resists ? 0.0F : 0.25F);
        GL11.glFogf(GL11.GL_FOG_END, resists ? 5.0F : 1.0F);
        event.setCanceled(true);
    }
}
