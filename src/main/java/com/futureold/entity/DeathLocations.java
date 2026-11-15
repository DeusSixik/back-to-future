package com.futureold.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import com.futureold.network.SignNet;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/**
 * 26.3's last death location of a player (Player.lastDeathLocation, which the recovery compass points to): set where
 * it dies (ServerPlayer.die: its dimension and block position), saved with it (LastDeathLocation) and kept on
 * respawning (restoreFrom) — in the persisted part of its entity data, which Forge copies to the respawned player. Its
 * own client learns of it when it joins, respawns or changes dimension (26.3's CommonPlayerSpawnInfo), and only it:
 * other players' are not sent.
 */
public final class DeathLocations {

    private static final String KEY = "LastDeathLocation";

    /** The local player's {dimension, x, y, z}, or null (client). */
    public static volatile int[] client;

    private static NBTTagCompound persisted(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    /** The player's last death location {dimension, x, y, z}, or null (server). */
    public static int[] get(EntityPlayer player) {
        NBTTagCompound p = persisted(player);
        if (!p.hasKey(KEY, 10)) {
            return null;
        }
        NBTTagCompound t = p.getCompoundTag(KEY);
        int[] pos = t.getIntArray("pos");
        return pos.length == 3 ? new int[] { t.getInteger("dimension"), pos[0], pos[1], pos[2] } : null;
    }

    /** ServerPlayer.die (after a totem had its chance and nothing cancelled the death). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.entityLiving instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.entityLiving;
        NBTTagCompound t = new NBTTagCompound();
        t.setInteger("dimension", player.dimension);
        t.setIntArray(
            "pos",
            new int[] { MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY),
                MathHelper.floor_double(player.posZ) });
        persisted(player).setTag(KEY, t);
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.player);
    }

    private static void sync(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            SignNet.sendDeathLocation((EntityPlayerMP) player, get(player));
        }
    }
}
