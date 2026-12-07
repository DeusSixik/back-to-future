package com.futureold.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import org.lwjgl.opengl.GL11;

import com.futureold.entity.Darkness;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The look of 26.3's darkness on the own player (LightmapRenderStateExtractor, DarknessFogEnvironment, FogRenderer):
 * its blend (MobEffectInstance.BlendState: toward 1 while it lasts more than 22 ticks, toward 0 after, a 22nd a
 * tick); the light lower by the blend (the gamma option less it) and pulsing darker (0.45 of it by a cosine of the
 * player's age, MixinEntityRenderer.updateLightmap); the fog from the view distance in to 15 blocks (starting at 3/4)
 * and darker by (1 - blend)², except in lava.
 */
public final class DarknessClient {

    private static float factor;
    private static float factorPrevious;

    /** getEffectBlendFactor at a partial tick. */
    public static float blend(float partial) {
        return factorPrevious + (factor - factorPrevious) * partial;
    }

    /** calculateDarknessScale: what the light loses (before the gamma). */
    public static float scale(EntityLivingBase camera, float blend, float partial) {
        float darkness = 0.45F * blend;
        return Math.max(0.0F, MathHelper.cos((camera.ticksExisted - partial) * (float) Math.PI * 0.025F) * darkness);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        factorPrevious = factor;
        if (mc.thePlayer == null) {
            factor = factorPrevious = 0.0F;
            return;
        }
        PotionEffect effect = Darkness.of(mc.thePlayer);
        float target = effect != null && effect.getDuration() > Darkness.BLEND_TICKS ? 1.0F : 0.0F;
        float step = 1.0F / Darkness.BLEND_TICKS;
        factor += MathHelper.clamp_float(target - factor, -step, step);
    }

    @SubscribeEvent
    public void onFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (!(event.entity instanceof EntityLivingBase) || Darkness.of((EntityLivingBase) event.entity) == null
            || event.block.getMaterial() == Material.lava) {
            return;
        }
        float distance = event.farPlaneDistance + (15.0F - event.farPlaneDistance)
            * blend((float) event.renderPartialTicks);
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, distance * 0.75F);
        GL11.glFogf(GL11.GL_FOG_END, distance);
    }

    /**
     * What the fog color is multiplied by (1 for none): (1 - blend)², except in lava (EntityRenderer.updateFogColor's
     * end, MixinEntityRendererLightmap: after every other change of the color).
     */
    public static float fogScale(float partial) {
        Minecraft mc = Minecraft.getMinecraft();
        float darkness = blend(partial);
        if (darkness <= 0.0F || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)
            || ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, mc.renderViewEntity, partial).getMaterial() == Material.lava) {
            return 1.0F;
        }
        return (1.0F - darkness) * (1.0F - darkness);
    }
}
