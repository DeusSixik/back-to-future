package com.futureold.client;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.Elytra;

/**
 * 26.3's ElytraOnPlayerSoundInstance: the wind of the own player's glide, looping, silent for the first second, then
 * fading in over the next; louder (and above 0.8 higher) the faster the flight; it ends a second after the glide does
 * not go on.
 */
public class ElytraSound extends MovingSound {

    private final EntityPlayer player;
    private int time;

    public ElytraSound(EntityPlayer player) {
        super(new ResourceLocation(FutureOld.MOD_ID, "item.elytra.flying"));
        this.player = player;
        this.repeat = true;
        this.field_147665_h = 0;
        this.volume = 0.1F;
    }

    @Override
    public void update() {
        this.time++;
        if (this.player.isDead || this.time > 20 && !Elytra.isFlying(this.player)) {
            this.donePlaying = true;
            return;
        }
        this.xPosF = (float) this.player.posX;
        this.yPosF = (float) this.player.boundingBox.minY;
        this.zPosF = (float) this.player.posZ;
        double mx = this.player.motionX, my = this.player.motionY, mz = this.player.motionZ;
        float speed = (float) (mx * mx + my * my + mz * mz);
        this.volume = speed >= 1.0E-7D ? Math.max(0.0F, Math.min(1.0F, speed / 4.0F)) : 0.0F;
        if (this.time < 20) {
            this.volume = 0.0F;
        } else if (this.time < 40) {
            this.volume *= (this.time - 20) / 20.0F;
        }
        this.field_147663_c = this.volume > 0.8F ? 1.0F + (this.volume - 0.8F) : 1.0F;
    }
}
