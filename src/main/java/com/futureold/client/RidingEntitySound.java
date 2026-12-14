package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.MovingSoundMinecartRiding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityBoatSeat;
import com.futureold.entity.EntityHappyGhast;
import com.futureold.entity.EntityModNautilus;
import com.futureold.entity.EntityZombieNautilus;

import net.minecraftforge.client.event.sound.PlaySoundEvent17;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 26.3's RidingEntitySoundInstance (LocalPlayer.startRiding, no attenuation): the sound of its rider's ride, 5 times its
 * speed (clamped to 1) once it moves at 0.01, silent at rest or out of its medium, until they get off. A nautilus's
 * (getRidingSound: entity.nautilus.riding, a zombie nautilus's entity.zombie_nautilus.riding) plays under water only, a happy ghast's (entity.happy_ghast.riding, from any of its places)
 * out of water only. A minecart's (RidingMinecartSoundInstance) is 0.75 times its horizontal speed, entity.minecart.inside
 * while its rider's eyes are out of water, entity.minecart.inside.underwater while in: they stand for 1.7.10's
 * MovingSoundMinecartRiding, which is not played. 1.7.10 starts no sound at volume 0: it starts at 1e-4.
 */
public final class RidingEntitySound extends MovingSound {

    private final EntityPlayer player;
    private final Entity entity;
    private final boolean underwaterSound;

    private RidingEntitySound(EntityPlayer player, Entity entity, String sound, boolean underwaterSound) {
        this(player, entity, new ResourceLocation(FutureOld.MOD_ID, sound), underwaterSound);
    }

    private RidingEntitySound(EntityPlayer player, Entity entity, ResourceLocation sound, boolean underwaterSound) {
        super(sound);
        this.player = player;
        this.entity = entity;
        this.underwaterSound = underwaterSound;
        this.xPosF = (float) entity.posX;
        this.yPosF = (float) entity.posY;
        this.zPosF = (float) entity.posZ;
        this.field_147666_i = ISound.AttenuationType.NONE;
        this.repeat = true;
        this.field_147665_h = 0;
        this.volume = 1.0E-4F;
    }

    /** The vehicle a player rides, a seat standing for its vehicle. */
    static Entity vehicle(EntityPlayer p) {
        Entity v = p == null ? null : p.ridingEntity;
        return v instanceof EntityBoatSeat ? ((EntityBoatSeat) v).vehicle() : v;
    }

    /** isUnderWater: the eyes in water (a minecart's rider's: RidingMinecartSoundInstance). */
    private boolean underWater() {
        Entity e = this.entity instanceof EntityMinecart ? this.player : this.entity;
        return e instanceof EntityModNautilus ? ((EntityModNautilus) e).isUnderWater()
            : e.isInsideOfMaterial(net.minecraft.block.material.Material.water);
    }

    @Override
    public void update() {
        if (this.entity.isDead || vehicle(this.player) != this.entity) {
            this.donePlaying = true;
            return;
        }
        if (this.underwaterSound != underWater()) {
            this.volume = 1.0E-4F;
            return;
        }
        if (this.entity instanceof EntityMinecart) {
            // its horizontal speed, 0 to 0.75
            float speed = (float) Math.sqrt(
                this.entity.motionX * this.entity.motionX + this.entity.motionZ * this.entity.motionZ);
            this.volume = speed >= 0.01F ? 0.75F * Math.min(speed, 1.0F) : 1.0E-4F;
        } else {
            double mx = this.entity.posX - this.entity.prevPosX;
            double my = this.entity.posY - this.entity.prevPosY;
            double mz = this.entity.posZ - this.entity.prevPosZ;
            float speed = (float) Math.sqrt(mx * mx + my * my + mz * mz);
            this.volume = speed >= 0.01F ? 5.0F * Math.min(Math.max(speed, 0.0F), 1.0F) : 1.0E-4F;
        }
        this.xPosF = (float) this.entity.posX;
        this.yPosF = (float) this.entity.posY;
        this.zPosF = (float) this.entity.posZ;
    }

    /** startRiding on the client: the sound starts when the player gets on (ClientTickEvent). */
    public static final class Starter {

        private Object vehicle;

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getMinecraft();
            Entity now = vehicle(mc.thePlayer);
            if (now != this.vehicle) {
                if (now instanceof EntityModNautilus) {
                    mc.getSoundHandler()
                        .playSound(
                            new RidingEntitySound(
                                mc.thePlayer,
                                now,
                                now instanceof EntityZombieNautilus ? "entity.zombie_nautilus.riding"
                                    : "entity.nautilus.riding",
                                true));
                } else if (now instanceof EntityHappyGhast) {
                    mc.getSoundHandler()
                        .playSound(new RidingEntitySound(mc.thePlayer, now, "entity.happy_ghast.riding", false));
                } else if (now instanceof EntityMinecart) {
                    mc.getSoundHandler()
                        .playSound(new RidingEntitySound(mc.thePlayer, now, "entity.minecart.inside.underwater", true));
                    mc.getSoundHandler()
                        .playSound(
                            new RidingEntitySound(mc.thePlayer, now, new ResourceLocation("minecart.inside"), false));
                }
            }
            this.vehicle = now;
        }

        /** 1.7.10's sound of riding a minecart (EntityClientPlayerMP.mountEntity): these two play instead. */
        @SubscribeEvent
        public void onPlay(PlaySoundEvent17 event) {
            if (event.sound instanceof MovingSoundMinecartRiding) {
                event.result = null;
            }
        }
    }
}
