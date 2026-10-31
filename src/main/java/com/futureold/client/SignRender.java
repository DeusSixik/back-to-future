package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.futureold.block.BlockModSign;
import com.futureold.block.TileModSign;

/**
 * The text of the signs, as 26.3's StandingSignRenderer, HangingSignRenderer and AbstractSignRenderer (the body is the
 * block's model): each side in its place and scale, lines of 10 (hanging: 9) centered. Dark text is the color at 0.4
 * in the light of the place; glowing text is the full color at full light, outlined with the dark color within 16
 * blocks.
 */
final class SignRender extends TileEntitySpecialRenderer {

    private static final int[][] OUTLINE = { { -1, -1 }, { 0, -1 }, { 1, -1 }, { -1, 0 }, { 1, 0 }, { -1, 1 }, { 0, 1 },
        { 1, 1 } };

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        if (!(te instanceof TileModSign) || !(te.getBlockType() instanceof BlockModSign)) {
            return;
        }
        TileModSign sign = (TileModSign) te;
        BlockModSign block = (BlockModSign) te.getBlockType();
        int meta = te.getBlockMetadata();
        Entity view = Minecraft.getMinecraft().renderViewEntity;
        boolean near = view != null
            && view.getDistanceSq(te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D) < 256.0D;
        for (int k = 0; k < 2; k++) {
            boolean front = k == 0;
            TileModSign.Side side = sign.side(front);
            if (side.isEmpty()) {
                continue;
            }
            GL11.glPushMatrix();
            boolean hanging = block.isHanging();
            GL11.glTranslated(x + 0.5D, y + (hanging ? 0.9375D : 0.5D), z + 0.5D);
            GL11.glRotatef(-block.yRot(meta), 0.0F, 1.0F, 0.0F);
            if (hanging) {
                GL11.glTranslatef(0.0F, -0.3125F, 0.0F);
            } else if (block.isWall()) {
                GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
            }
            if (!front) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }
            float s;
            if (hanging) {
                GL11.glTranslatef(0.0F, -0.32F, 0.073F);
                s = 0.0140625F;
            } else {
                GL11.glTranslatef(0.0F, 0.33333334F, 0.046666667F);
                s = 0.010416667F;
            }
            GL11.glScalef(s, -s, s);
            drawText(side, hanging ? 9 : 10, near);
            GL11.glPopMatrix();
        }
    }

    private void drawText(TileModSign.Side side, int lineHeight, boolean near) {
        FontRenderer font = func_147498_b();
        int dark = side.darkColor();
        int color = side.glowing ? TileModSign.TEXT_COLORS[side.color] : dark;
        boolean outline = side.glowing && near;
        GL11.glNormal3f(0.0F, 0.0F, -1.0F);
        GL11.glDepthMask(false);
        float lx = OpenGlHelper.lastBrightnessX;
        float ly = OpenGlHelper.lastBrightnessY;
        if (side.glowing) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        }
        for (int i = 0; i < 4; i++) {
            String line = side.lines[i];
            if (line.isEmpty()) {
                continue;
            }
            int tx = -font.getStringWidth(line) / 2;
            int ty = i * lineHeight - lineHeight * 2;
            if (outline) {
                for (int[] o : OUTLINE) {
                    font.drawString(line, tx + o[0], ty + o[1], dark);
                }
            }
            font.drawString(line, tx, ty, color);
        }
        if (side.glowing) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        }
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

}
