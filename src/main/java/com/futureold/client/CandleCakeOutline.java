package com.futureold.client;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;

import org.lwjgl.opengl.GL11;

import com.futureold.block.BlockCandleCake;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** A cake with a candle is outlined as 26.3's shape: its cake and its candle, each a box (RenderGlobal's look). */
public final class CandleCakeOutline {

    @SubscribeEvent
    public void onHighlight(DrawBlockHighlightEvent event) {
        MovingObjectPosition t = event.target;
        if (t == null || t.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK
            || !(event.player.worldObj.getBlock(t.blockX, t.blockY, t.blockZ) instanceof BlockCandleCake)) {
            return;
        }
        event.setCanceled(true);
        EntityPlayer p = event.player;
        double px = p.lastTickPosX + (p.posX - p.lastTickPosX) * event.partialTicks;
        double py = p.lastTickPosY + (p.posY - p.lastTickPosY) * event.partialTicks;
        double pz = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * event.partialTicks;
        GL11.glEnable(GL11.GL_BLEND);
        org.lwjgl.opengl.GL14.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
        GL11.glLineWidth(2.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(false);
        double e = 0.002D;
        for (int[] b : BlockCandleCake.BOXES) {
            RenderGlobal.drawOutlinedBoundingBox(
                AxisAlignedBB
                    .getBoundingBox(
                        t.blockX + b[0] / 16.0D,
                        t.blockY + b[1] / 16.0D,
                        t.blockZ + b[2] / 16.0D,
                        t.blockX + b[3] / 16.0D,
                        t.blockY + b[4] / 16.0D,
                        t.blockZ + b[5] / 16.0D)
                    .expand(e, e, e)
                    .getOffsetBoundingBox(-px, -py, -pz),
                -1);
        }
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
    }
}
