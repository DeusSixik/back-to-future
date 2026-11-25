package com.futureold.entity;

import net.minecraft.entity.passive.EntityBat;

/**
 * 26.3's Bat's flyAnimationState and restAnimationState on 1.7.10's bat (MixinEntityBat): set each client tick
 * (setupAnimationStates), the resting one while it hangs; client/ModelBat26 plays them.
 */
public interface BatAnimations {

    AnimationState futureold$flyAnimationState();

    AnimationState futureold$restAnimationState();

    static BatAnimations of(EntityBat bat) {
        return (BatAnimations) bat;
    }
}
