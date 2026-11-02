package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityBee;

/**
 * 26.3's BeeFlyingSoundInstance and BeeAggressiveSoundInstance: a bee's buzz, louder and higher the faster it flies
 * (lower for an adult than a baby), silent at rest; it turns to the angry buzz and back as the bee's anger does.
 */
public final class BeeSound extends MovingSound {

    /** SoundManager.queueTickingSound: the sounds to start on the next client tick. */
    private static final java.util.List<BeeSound> QUEUE = new java.util.ArrayList<>();

    /** Starts the queued sounds (ClientTickEvent). */
    public static final class Queue {

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onTick(cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent event) {
            if (event.phase != cpw.mods.fml.common.gameevent.TickEvent.Phase.END || QUEUE.isEmpty()) {
                return;
            }
            java.util.List<BeeSound> now = new java.util.ArrayList<>(QUEUE);
            QUEUE.clear();
            for (BeeSound s : now) {
                Minecraft.getMinecraft()
                    .getSoundHandler()
                    .playSound(s);
            }
        }
    }

    private final EntityBee bee;
    private final boolean aggressive;
    private boolean hasSwitched;

    BeeSound(EntityBee bee, boolean aggressive) {
        super(new ResourceLocation(FutureOld.MOD_ID, aggressive ? "entity.bee.loop_aggressive" : "entity.bee.loop"));
        this.bee = bee;
        this.aggressive = aggressive;
        this.xPosF = (float) bee.posX;
        this.yPosF = (float) bee.posY;
        this.zPosF = (float) bee.posZ;
        this.repeat = true;
        this.field_147665_h = 0;
        // canStartSilent: 1.7.10 does not start a sound at no volume
        this.volume = 1.0E-4F;
    }

    @Override
    public void update() {
        boolean shouldSwitch = this.aggressive != this.bee.isAngry();
        if (shouldSwitch && !this.donePlaying) {
            // queueTickingSound: started after the sounds' update, not while it goes through them
            QUEUE.add(new BeeSound(this.bee, !this.aggressive));
            this.hasSwitched = true;
        }
        if (!this.bee.isDead && !this.hasSwitched) {
            this.xPosF = (float) this.bee.posX;
            this.yPosF = (float) this.bee.posY;
            this.zPosF = (float) this.bee.posZ;
            float speed = MathHelper
                .sqrt_double(this.bee.motionX * this.bee.motionX + this.bee.motionZ * this.bee.motionZ);
            if (speed >= 0.01F) {
                float min = this.bee.isChild() ? 1.1F : 0.7F;
                float max = this.bee.isChild() ? 1.5F : 1.1F;
                float t = MathHelper.clamp_float(speed, min, max);
                this.field_147663_c = min + t * (max - min);
                this.volume = MathHelper.clamp_float(speed, 0.0F, 0.5F) * 1.2F;
            } else {
                this.field_147663_c = 0.0F;
                this.volume = 1.0E-4F;
            }
        } else {
            this.donePlaying = true;
        }
    }
}
