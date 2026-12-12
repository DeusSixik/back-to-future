package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The mod's lines on the F3 screen (left, after the game's): Bedrock's snowy leaves (the phase, and for the leaves
 * looked at why they are or are not frosted — client/SnowyLeaves) and 26.3's fog in the open (client/WorldFog).
 */
public final class DebugLines {

    @SubscribeEvent
    public void onText(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!mc.gameSettings.showDebugInfo || mc.theWorld == null) {
            return;
        }
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            event.left.add(SnowyLeaves.debug(mc.theWorld, hit.blockX, hit.blockY, hit.blockZ));
        } else {
            event.left.add(SnowyLeaves.debug(null, 0, 0, 0));
        }
        event.left.add(WorldFog.debug());
    }
}
