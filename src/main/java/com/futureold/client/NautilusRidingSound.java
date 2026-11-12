package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityModNautilus;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 26.3's RidingEntitySoundInstance of a nautilus (LocalPlayer.startRiding: entity.nautilus.riding, under water only,
 * no attenuation): the sound of its rider's ride, 5 times its speed (clamped to 1) once it moves at 0.01, silent
 * above water or at rest, until they get off. 1.7.10 starts no sound at volume 0: it starts at 1e-4.
 */
public final class NautilusRidingSound extends MovingSound {

    private final EntityPlayer player;
    private final EntityModNautilus nautilus;

    private NautilusRidingSound(EntityPlayer player, EntityModNautilus nautilus) {
        super(new ResourceLocation(FutureOld.MOD_ID, "entity.nautilus.riding"));
        this.player = player;
        this.nautilus = nautilus;
        this.xPosF = (float) nautilus.posX;
        this.yPosF = (float) nautilus.posY;
        this.zPosF = (float) nautilus.posZ;
        this.field_147666_i = ISound.AttenuationType.NONE;
        this.repeat = true;
        this.field_147665_h = 0;
        this.volume = 1.0E-4F;
    }

    @Override
    public void update() {
        if (this.nautilus.isDead || this.player.ridingEntity != this.nautilus) {
            this.donePlaying = true;
            return;
        }
        if (!this.nautilus.isUnderWater()) {
            this.volume = 1.0E-4F;
            return;
        }
        double mx = this.nautilus.posX - this.nautilus.prevPosX;
        double my = this.nautilus.posY - this.nautilus.prevPosY;
        double mz = this.nautilus.posZ - this.nautilus.prevPosZ;
        float speed = (float) Math.sqrt(mx * mx + my * my + mz * mz);
        this.volume = speed >= 0.01F ? 5.0F * Math.min(Math.max(speed, 0.0F), 1.0F) : 1.0E-4F;
        this.xPosF = (float) this.nautilus.posX;
        this.yPosF = (float) this.nautilus.posY;
        this.zPosF = (float) this.nautilus.posZ;
    }

    /** startRiding on the client: the sound starts when the player gets on a nautilus (ClientTickEvent). */
    public static final class Starter {

        private Object vehicle;

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getMinecraft();
            Object now = mc.thePlayer == null ? null : mc.thePlayer.ridingEntity;
            if (now != this.vehicle && now instanceof EntityModNautilus) {
                mc.getSoundHandler()
                    .playSound(new NautilusRidingSound(mc.thePlayer, (EntityModNautilus) now));
            }
            this.vehicle = now;
        }
    }
}
