package com.futureold.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.entity.EntityCreaking;

/**
 * 26.3's CreakingRenderer: its texture, shadow 0.6, and its eyes (LivingEntityEmissiveLayer with RenderTypes.eyes:
 * added on at full light, not writing depth, seen when it is invisible too) while it is awake, or blinking as it tears
 * down. Tearing down it is not tipped over nor reddened (its tear-down keeps 1.7.10's deathTime at 0).
 */
final class RenderCreaking extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/creaking/creaking.png");
    private static final ResourceLocation EYES = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/creaking/creaking_eyes.png");

    RenderCreaking() {
        super(new ModelCreaking(false), 0.6F);
        setRenderPassModel(new ModelCreaking(true));
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partial) {
        if (pass != 0) {
            return -1;
        }
        EntityCreaking creaking = (EntityCreaking) entity;
        boolean eyesGlowing = creaking.isTearingDown() ? creaking.hasGlowingEyes() : creaking.isActive();
        if (!eyesGlowing) {
            return -1;
        }
        bindTexture(EYES);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(false);
        int light = 61680;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return 1;
    }
}
