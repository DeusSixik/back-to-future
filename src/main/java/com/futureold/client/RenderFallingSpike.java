package com.futureold.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.futureold.entity.EntityFallingSpike;

/** A falling stalactite: its crossed planes, with the sprite of its thickness. */
final class RenderFallingSpike extends Render {

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityFallingSpike e = (EntityFallingSpike) entity;
        if (e.block == null) {
            return;
        }
        if (e.block.getRenderType() == 0) {
            // A falling full block (suspicious sand, gravel): RenderFallingBlock's drawing
            GL11.glPushMatrix();
            GL11.glTranslated(x, y, z);
            bindEntityTexture(entity);
            GL11.glDisable(GL11.GL_LIGHTING);
            this.field_147909_c.blockAccess = e.worldObj;
            this.field_147909_c.setRenderBoundsFromBlock(e.block);
            this.field_147909_c.renderBlockSandFalling(
                e.block,
                e.worldObj,
                net.minecraft.util.MathHelper.floor_double(e.posX),
                net.minecraft.util.MathHelper.floor_double(e.posY),
                net.minecraft.util.MathHelper.floor_double(e.posZ),
                e.meta);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glPopMatrix();
            return;
        }
        IIcon icon = e.block.getIcon(0, e.meta);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        bindEntityTexture(entity);
        GL11.glDisable(GL11.GL_LIGHTING);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setBrightness(entity.getBrightnessForRender(partialTicks));
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        this.field_147909_c.drawCrossedSquares(icon, -0.5D, -0.5D, -0.5D, 1.0F);
        t.draw();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationBlocksTexture;
    }

}
