package com.futureold.compat;

import com.futureold.entity.Elytra;
import com.grihail.modernposes.api.ModernPoses;
import com.grihail.modernposes.api.PoseSet;

/**
 * What the mod asks of Modern Poses (modid {@code modernposes}, a required dependency): a player gliding on elytra
 * takes 26.3's fall flying pose (a 0.6 high box, the eyes at 0.4, the body along the flight).
 */
public final class Poses {

    private Poses() {}

    /** Call in init. */
    public static void register() {
        // 26.3's Player.getDesiredPose: swimming comes before fall flying
        ModernPoses
            .registerTrigger(p -> Elytra.isFlying(p) && !ModernPoses.isSprintSwimming(p) ? PoseSet.FALL_FLYING : null);
    }
}
