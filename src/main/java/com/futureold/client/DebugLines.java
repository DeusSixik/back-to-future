package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The mod's lines on the F3 screen (left, after the game's): Bedrock's snowy leaves (the phase, and for the leaves
 * looked at why they are or are not frosted — client/SnowyLeaves), 26.3's fog in the open (client/WorldFog) and, in a
 * world "Default (26.3)", the vanilla biome other mods see at the player (the chunk's array: worldgen/platform/
 * VanillaBiomes) next to 26.3's.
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
        if (com.futureold.worldgen.platform.Biomes3D.has26(mc.theWorld) && mc.thePlayer != null) {
            int x = net.minecraft.util.MathHelper.floor_double(mc.thePlayer.posX);
            int y = net.minecraft.util.MathHelper.floor_double(mc.thePlayer.posY);
            int z = net.minecraft.util.MathHelper.floor_double(mc.thePlayer.posZ);
            net.minecraft.world.biome.BiomeGenBase vanilla = mc.theWorld.getBiomeGenForCoords(x, z);
            net.minecraft.world.biome.BiomeGenBase own = com.futureold.worldgen.platform.Biomes3D.point(mc.theWorld, x, y, z);
            event.left.add("[Biome 26.3] " + own.biomeName + ", to other mods " + vanilla.biomeName + " (" + vanilla.biomeID + ")");
        }
    }
}
