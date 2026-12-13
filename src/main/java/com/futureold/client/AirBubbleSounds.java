package com.futureold.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.futureold.FutureOld;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Hud.extractAirBubbles' sound: under water, each air bubble that bursts on the bar pops (ui.hud.bubble_pop), louder
 * past the third empty one and higher past the fifth; once a bubble. Only while the bar is drawn (the HUD shown, a mode
 * that can be hurt). 1.7.10's bar is still 1.7.10's: only the sound.
 */
public final class AirBubbleSounds {

    private int lastBubblePopSoundPlayed;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) {
            return;
        }
        EntityPlayer p = mc.thePlayer;
        if (p == null || mc.theWorld == null || mc.gameSettings.hideGUI || mc.playerController == null
            || !mc.playerController.shouldDrawHUD()) {
            return;
        }
        int max = 300;
        int air = Math.max(0, Math.min(p.getAir(), max));
        boolean underWater = p.isInsideOfMaterial(Material.water);
        if (!underWater && air >= max) {
            return;
        }
        int full = bubble(air, max, -2);
        int popping = bubble(air, max, 0);
        int empty = 10 - bubble(air, max, air != 0 && underWater ? 1 : 0);
        if (!underWater) {
            this.lastBubblePopSoundPlayed = 0;
        }
        // The bubble drawn bursting: the one past the full ones, under water
        if (full != popping && underWater && popping >= 1 && popping <= 10
            && this.lastBubblePopSoundPlayed != popping) {
            float volume = 0.5F + 0.1F * Math.max(0, empty - 3 + 1);
            float pitch = 1.0F + 0.1F * Math.max(0, empty - 5 + 1);
            mc.theWorld.playSound(p.posX, p.posY, p.posZ, FutureOld.MOD_ID + ":ui.hud.bubble_pop", volume, pitch, false);
            this.lastBubblePopSoundPlayed = popping;
        }
    }

    /** getCurrentAirSupplyBubble. */
    private static int bubble(int air, int max, int offset) {
        return MathHelper.ceiling_float_int((float) ((air + offset) * 10) / max);
    }
}
