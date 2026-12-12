package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import org.lwjgl.opengl.GL11;

import com.futureold.entity.Darkness;
import com.futureold.compat.Height;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's fog in the open (FogRenderer with AtmosphericFogEnvironment), in place of 1.7.10's (linear from 3/4 of the
 * render distance): two fogs, the larger of them —
 * <ul>
 * <li>the environment's, spherical: from the dimension's fog_start_distance to fog_end_distance (0 to 1024; the
 * Nether 10 to 96), the faint blue haze over the whole world; rain pulls it in (start -160, end -256, not under 96)
 * as the camera's sky light and the biome's precipitation say, the dragon's fight to 10..96;</li>
 * <li>the render distance's, cylindrical: over its last tenth (4 to 64 blocks).</li>
 * </ul>
 * Only where 1.7.10 gives its normal fog (RenderFogEvent: not in water, lava, powder snow or milk, not blind or in the
 * Darkness — those keep their own, as in 26.3's list). The terrain draws both by its program ({@link TerrainShader},
 * Angelica's patched one); the rest of the world has GL's one linear fog, set to the one of the two that closes first.
 * The sky keeps 1.7.10's.
 */
public final class WorldFog {

    /** The world's fog this frame is this one (the terrain programs read it). */
    public static boolean atmospheric;
    public static float envStart;
    public static float envEnd = 1024.0F;
    public static float renderStart;
    public static float renderEnd;

    private static float rainFogMultiplier;
    private static long lastNanos;

    /** Every setup of the fog (canceled or not) starts as not this one. */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        atmospheric = false;
    }

    @SubscribeEvent
    public void onFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (event.fogMode < 0) {
            return;
        }
        if (event.entity == null || Darkness.of(event.entity) != null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        if (world == null) {
            return;
        }
        float partial = (float) event.renderPartialTicks;
        updateRain(world, event.entity, partial);
        boolean nether = world.provider.isHellWorld;
        float start = nether ? 10.0F : 0.0F;
        float end = nether ? 96.0F : 1024.0F;
        start += -160.0F * rainFogMultiplier;
        end = Math.max(Math.min(96.0F, end), end + -256.0F * rainFogMultiplier);
        if (dragonFog(world)) {
            start = Math.min(start, 10.0F);
            end = Math.min(end, 96.0F);
        }
        float distance = mc.gameSettings.renderDistanceChunks * 16.0F;
        float span = MathHelper.clamp_float(distance / 10.0F, 4.0F, 64.0F);
        envStart = start;
        envEnd = end;
        renderStart = distance - span;
        renderEnd = distance;
        atmospheric = true;
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        if (end <= distance) {
            GL11.glFogf(GL11.GL_FOG_START, start);
            GL11.glFogf(GL11.GL_FOG_END, end);
        } else {
            GL11.glFogf(GL11.GL_FOG_START, renderStart);
            GL11.glFogf(GL11.GL_FOG_END, renderEnd);
        }
    }

    /** 26.3's updateRainFogState, eased by the frame's time in ticks. */
    private static void updateRain(World world, EntityLivingBase camera, float partial) {
        long nanos = System.nanoTime();
        float deltaTicks = lastNanos == 0L ? 0.0F : Math.min(20.0F, (nanos - lastNanos) / 5.0E7F);
        lastNanos = nanos;
        // The camera's block, as 1.7.10's fog finds the block it is in (ActiveRenderInfo)
        Vec3 eye = ActiveRenderInfo.projectViewFromEntity(camera, partial);
        int x = MathHelper.floor_double(eye.xCoord);
        int y = MathHelper.floor_double(eye.yCoord);
        int z = MathHelper.floor_double(eye.zCoord);
        float sky = Height.isOutside(world, y) ? (y < Height.minY(world) ? 0.0F : 15.0F)
            : world.getSavedLightValue(EnumSkyBlock.Sky, x, y, z);
        float skyLight = MathHelper.clamp_float((sky - 8.0F) / 7.0F, 0.0F, 1.0F);
        BiomeGenBase biome = com.futureold.worldgen.platform.Biomes3D.point(world, x, y, z);
        boolean rains = biome.getEnableSnow() || biome.canSpawnLightningBolt();
        float target = world.getRainStrength(partial) * skyLight * (rains ? 1.0F : 0.5F);
        rainFogMultiplier += (target - rainFogMultiplier) * Math.min(1.0F, deltaTicks * 0.2F);
    }

    /** 26.3's boss overlay that makes world fog: the dragon's (its bar is up). */
    public static boolean dragonFog(World world) {
        if (world == null || BossStatus.statusBarTime <= 0 || BossStatus.bossName == null) {
            return false;
        }
        for (Object o : world.loadedEntityList) {
            if (o instanceof EntityDragon && BossStatus.bossName.equals(
                ((EntityDragon) o).func_145748_c_()
                    .getFormattedText())) {
                return true;
            }
        }
        return false;
    }
}
