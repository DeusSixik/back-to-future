package com.futureold.compat;

import com.futureold.entity.Elytra;
import com.futureold.entity.Riptide;
import com.grihail.modernposes.api.ModernPoses;
import com.grihail.modernposes.api.PoseSet;

/**
 * What the mod asks of Modern Poses (modid {@code modernposes}, a required dependency): a player gliding on elytra
 * takes 26.3's fall flying pose (a 0.6 high box, the eyes at 0.4, the body along the flight), one spinning on a
 * riptide trident (entity/Riptide) the spin attack pose (as high, the body along the look, spinning).
 */
public final class Poses {

    private Poses() {}

    /** Call in init. */
    public static void register() {
        // 26.3's Player.getDesiredPose: swimming comes before fall flying
        ModernPoses
            .registerTrigger(p -> Elytra.isFlying(p) && !ModernPoses.isSprintSwimming(p) ? PoseSet.FALL_FLYING : null);
        // then (after swimming) the auto spin attack
        ModernPoses.registerTrigger(
            p -> Riptide.isSpinning(p) && !ModernPoses.isSprintSwimming(p) ? PoseSet.SPIN_ATTACK : null);
    }
}
