package com.futureold.client;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraftforge.client.event.FOVUpdateEvent;

import com.futureold.entity.EntityModBoat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * In a boat the sprint key does nothing in 26.3; in 1.7.10 it still makes the player sprint, which widens the view.
 * The view is kept as without the sprint (its 30% more speed taken out of vanilla's getFOVMultiplier).
 */
public final class BoatView {

    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        if (!(event.entity.ridingEntity instanceof EntityModBoat) || !event.entity.isSprinting()) {
            return;
        }
        double walk = event.entity.capabilities.getWalkSpeed();
        double speed = event.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getAttributeValue();
        if (walk <= 0.0D) {
            return;
        }
        double sprinting = (speed / walk + 1.0D) / 2.0D;
        double walking = (speed / 1.3D / walk + 1.0D) / 2.0D;
        event.newfov = (float) (event.newfov * walking / sprinting);
    }

}
