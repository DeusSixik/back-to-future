package com.futureold.compat;

import com.futureold.entity.Elytra;
import com.grihail.modernposes.api.ModernPoses;
import com.grihail.modernposes.api.PoseSet;

import cpw.mods.fml.common.Loader;

/**
 * Modern Poses (modid {@code modernposes}), a soft dependency: every call to its API is here, and goes through
 * {@link Api} only when the mod is loaded. With it, a player gliding on elytra takes 26.3's fall flying pose (a 0.6
 * high box, the eyes at 0.4, the body along the flight); without it, gliding keeps the standing box and model.
 */
public final class Poses {

    public static final boolean LOADED = Loader.isModLoaded("modernposes");

    private Poses() {}

    /** Call in init. */
    public static void register() {
        if (LOADED) {
            try {
                Api.register();
            } catch (LinkageError e) { // Modern Poses older than 1.1.0: no pose triggers
                com.futureold.FutureOld.LOGGER.warn(
                    "Modern Poses is older than 1.1.0: gliding on elytra keeps the standing pose ({})",
                    e.toString());
            }
        }
    }

    /** The calls themselves; loaded only with the mod. */
    private static final class Api {

        static void register() {
            // 26.3's Player.getDesiredPose: swimming comes before fall flying
            ModernPoses.registerTrigger(
                p -> Elytra.isFlying(p) && !ModernPoses.isSprintSwimming(p) ? PoseSet.FALL_FLYING : null);
        }
    }
}
