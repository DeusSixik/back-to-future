package com.futureold.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import org.lwjgl.opengl.GL11;

import com.futureold.block.BlockMilk;
import com.futureold.block.BlockPowderSnow;
import com.futureold.entity.Darkness;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The look of 26.3's darkness on the own player (LightmapRenderStateExtractor, DarknessFogEnvironment, FogRenderer):
 * its blend (MobEffectInstance.BlendState: toward 1 while it lasts more than 22 ticks, toward 0 after, a 22nd a
 * tick); the light lower by the blend (the gamma option less it) and pulsing darker (0.45 of it by a cosine of the
 * player's age, MixinEntityRenderer.updateLightmap); the fog from the view distance in to 15 blocks (starting at 3/4)
 * and darker by (1 - blend)², except in lava and powder snow; no sky at all while it (or blindness) is on
 * ({@link #skyBlocked}).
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
        setFog(event.farPlaneDistance, (float) event.renderPartialTicks);
    }

    /**
     * Where another fog cancels FogDensity (1.7.10 then sends no RenderFogEvent): under water (client/WaterView) the
     * darkness's still, as in 26.3's list of fog environments darkness's comes before water's — lava's, powder snow's
     * and blindness's before it (and milk's, the mod's, kept); the same over a fog of another mod (HBM's soot).
     */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (!event.isCanceled() || !(event.entity instanceof EntityLivingBase)
            || event.block.getMaterial() == Material.lava || event.block instanceof BlockPowderSnow
            || event.block instanceof BlockMilk) {
            return;
        }
        EntityLivingBase entity = (EntityLivingBase) event.entity;
        if (Darkness.of(entity) == null || entity.isPotionActive(Potion.blindness)) {
            return;
        }
        setFog(Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16.0F, (float) event.renderPartialTicks);
    }

    /** DarknessFogEnvironment.setupFog: from the render distance in to 15 blocks by the blend, starting at 3/4. */
    private static void setFog(float renderDistance, float partial) {
        float distance = renderDistance + (15.0F - renderDistance) * blend(partial);
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, distance * 0.75F);
        GL11.glFogf(GL11.GL_FOG_END, distance);
    }

    /**
     * Camera's doesMobEffectBlockSky: with blindness or darkness on the camera's entity 26.3 draws no sky at all
     * (LevelRenderer.addSkyPass) — no sky plane, sunrise, sun, moon or stars — and the frame's background is the fog's
     * color (the clear color, darkened by the blend: {@link #fogScale}); clouds and the world beyond the fog end in
     * the same color. RenderGlobal.renderSky skipped whole (MixinRenderGlobalFade), with a dimension's own sky
     * renderer (IRenderHandler) too: HBM's overworld sky sets its own fog for the sky (0 to the render distance), and
     * ExtendedHeight's sky fog pulls the fog's end under the darkness's start.
     */
    public static boolean skyBlocked() {
        EntityLivingBase camera = Minecraft.getMinecraft().renderViewEntity;
        return camera != null && (camera.isPotionActive(Potion.blindness) || Darkness.of(camera) != null);
    }

    /**
     * What the fog color is multiplied by (1 for none): (1 - blend)², except in lava and powder snow
     * (FogRenderer.computeFogColor; EntityRenderer.updateFogColor's end, MixinEntityRendererLightmap: after every other
     * change of the color).
     */
    public static float fogScale(float partial) {
        Minecraft mc = Minecraft.getMinecraft();
        float darkness = blend(partial);
        if (darkness <= 0.0F || mc.theWorld == null || mc.renderViewEntity == null) {
            return 1.0F;
        }
        net.minecraft.block.Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, mc.renderViewEntity, partial);
        if (block.getMaterial() == Material.lava || block instanceof BlockPowderSnow) {
            return 1.0F;
        }
        return (1.0F - darkness) * (1.0F - darkness);
    }
}
