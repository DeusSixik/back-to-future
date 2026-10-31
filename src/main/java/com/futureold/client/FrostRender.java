package com.futureold.client;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.block.BlockMilk;
import com.futureold.block.BlockPowderSnow;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * What powder snow does to the screen, as 26.3: the frost around the edges (as strong as the player is frozen), the
 * frozen hearts once fully frozen, and the white fog with the eyes in the snow.
 */
public final class FrostRender {

    private static final ResourceLocation OUTLINE = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/misc/powder_snow_outline.png");

    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");

    private final Minecraft mc = Minecraft.getMinecraft();
    /** The top of the hearts, as GuiIngameForge places them (read before it draws them). */
    private int heartsTop;

    @SubscribeEvent
    public void onOverlayPost(RenderGameOverlayEvent.Post event) {
        EntityPlayer p = this.mc.thePlayer;
        if (p == null || event.type != RenderGameOverlayEvent.ElementType.HELMET) {
            return;
        }
        float frozen = BlockPowderSnow.percentFrozen(p);
        if (frozen > 0) {
            screen(event.resolution, frozen);
        }
    }

    private void screen(ScaledResolution res, float alpha) {
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
        this.mc.getTextureManager()
            .bindTexture(OUTLINE);
        double w = res.getScaledWidth_double();
        double h = res.getScaledHeight_double();
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(0.0D, h, -90.0D, 0.0D, 1.0D);
        t.addVertexWithUV(w, h, -90.0D, 1.0D, 1.0D);
        t.addVertexWithUV(w, 0.0D, -90.0D, 1.0D, 0.0D);
        t.addVertexWithUV(0.0D, 0.0D, -90.0D, 0.0D, 0.0D);
        t.draw();
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @SubscribeEvent
    public void onOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.HEALTH) {
            this.heartsTop = event.resolution.getScaledHeight() - GuiIngameForge.left_height;
        }
    }

    /**
     * The hearts of health turn frozen (not absorption ones; poison and wither come first), drawn over vanilla's at
     * the places GuiIngameForge.renderHealth gave them, its jitter included.
     */
    @SubscribeEvent
    public void onHealthPost(RenderGameOverlayEvent.Post event) {
        EntityPlayer p = this.mc.thePlayer;
        if (p == null || event.type != RenderGameOverlayEvent.ElementType.HEALTH
            || !BlockPowderSnow.fullyFrozen(p)
            || p.isPotionActive(Potion.poison)
            || p.isPotionActive(Potion.wither)) {
            return;
        }
        int health = MathHelper.ceiling_float_int(p.getHealth());
        float max = (float) p.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.maxHealth)
            .getAttributeValue();
        float absorb = p.getAbsorptionAmount();
        int rows = MathHelper.ceiling_float_int((max + absorb) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (rows - 2), 3);
        Random rand = new Random(this.mc.ingameGUI.getUpdateCounter() * 312871L);
        int regen = p.isPotionActive(Potion.regeneration) ? this.mc.ingameGUI.getUpdateCounter() % 25 : -1;
        boolean hardcore = this.mc.theWorld.getWorldInfo()
            .isHardcoreModeEnabled();
        String kind = hardcore ? "frozen_hardcore_" : "frozen_";
        int left = event.resolution.getScaledWidth() / 2 - 91;
        float absorbLeft = absorb;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        for (int i = MathHelper.ceiling_float_int((max + absorb) / 2.0F) - 1; i >= 0; --i) {
            int row = MathHelper.ceiling_float_int((i + 1) / 10.0F) - 1;
            int x = left + i % 10 * 8;
            int y = this.heartsTop - row * rowHeight;
            if (health <= 4) {
                y += rand.nextInt(2);
            }
            if (i == regen) {
                y -= 2;
            }
            if (absorbLeft > 0.0F) {
                absorbLeft -= 2.0F;
                continue;
            }
            if (i * 2 + 1 < health) {
                heart(kind + "full", x, y);
            } else if (i * 2 + 1 == health) {
                heart(kind + "half", x, y);
            }
        }
        GL11.glDisable(GL11.GL_BLEND);
        this.mc.getTextureManager()
            .bindTexture(ICONS);
    }

    private void heart(String sprite, int x, int y) {
        this.mc.getTextureManager()
            .bindTexture(new ResourceLocation(FutureOld.MOD_ID, "textures/gui/heart/" + sprite + ".png"));
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + 9, 0.0D, 0.0D, 1.0D);
        t.addVertexWithUV(x + 9, y + 9, 0.0D, 1.0D, 1.0D);
        t.addVertexWithUV(x + 9, y, 0.0D, 1.0D, 0.0D);
        t.addVertexWithUV(x, y, 0.0D, 0.0D, 0.0D);
        t.draw();
    }

    /** The air bubbles under milk: Forge draws them only in water (GuiIngameForge.renderAir), so here the same. */
    @SubscribeEvent
    public void onAirPost(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.type != RenderGameOverlayEvent.ElementType.AIR || mc.thePlayer.isInsideOfMaterial(Material.water)
            || !BlockMilk.eyesIn(mc.thePlayer)) {
            return;
        }
        int left = event.resolution.getScaledWidth() / 2 + 91;
        int top = event.resolution.getScaledHeight() - GuiIngameForge.right_height;
        int air = mc.thePlayer.getAir();
        int full = MathHelper.ceiling_double_int((air - 2) * 10.0D / 300.0D);
        int partial = MathHelper.ceiling_double_int(air * 10.0D / 300.0D) - full;
        mc.getTextureManager()
            .bindTexture(Gui.icons);
        GL11.glEnable(GL11.GL_BLEND);
        for (int i = 0; i < full + partial; i++) {
            mc.ingameGUI.drawTexturedModalRect(left - i * 8 - 9, top, i < full ? 16 : 25, 18, 9, 9);
        }
        GL11.glDisable(GL11.GL_BLEND);
        GuiIngameForge.right_height += 10;
    }

    /** 26.3's fog in powder snow: color (0.623, 0.734, 0.785); in milk white. */
    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (event.block instanceof BlockPowderSnow) {
            event.red = 0.623F;
            event.green = 0.734F;
            event.blue = 0.785F;
        } else if (event.block instanceof BlockMilk) {
            event.red = 0.97F;
            event.green = 0.97F;
            event.blue = 0.95F;
        }
    }

    /**
     * Thick as in lava (1.7.10's: exponential, density 2) in milk, lighter in powder snow. A cancelled event
     * only sets the density, so the mode is set here too.
     */
    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (event.block instanceof BlockPowderSnow || event.block instanceof BlockMilk) {
            GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_EXP);
            // Powder snow's faces hide what is beyond it: a lighter haze than milk's
            event.density = event.block instanceof BlockMilk ? 2.0F : 0.6F;
            event.setCanceled(true);
        }
    }

}
