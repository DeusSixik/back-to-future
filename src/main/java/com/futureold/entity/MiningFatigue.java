package com.futureold.entity;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.player.PlayerEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's mining fatigue (Player.getDestroySpeed): the speed times 0.3 to the power of its level (0.3, 0.09, 0.027,
 * 0.0081, ...), where 1.7.10 takes a fifth off a level (0.8, 0.6, 0.4, 0.2, then nothing). The elder guardian's
 * curse is level III: in 26.3 next to no digging at all. 1.7.10's factor is taken back out of the speed it hands
 * the event; from level V on it leaves nothing to take it out of (0 or less, no digging), as 26.3 all but does.
 */
public final class MiningFatigue {

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        PotionEffect effect = event.entityPlayer.getActivePotionEffect(Potion.digSlowdown);
        if (effect == null) {
            return;
        }
        int amplifier = effect.getAmplifier();
        float old = 1.0F - (amplifier + 1) * 0.2F;
        if (old > 0.0F) {
            event.newSpeed = event.newSpeed / old * (float) Math.pow(0.3D, amplifier + 1);
        }
    }
}
