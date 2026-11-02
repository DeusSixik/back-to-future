package com.futureold.entity.ai;

/** A mob run by the 26.3 AI port: its controls, goals and navigation are in its {@link MobAi}. */
public interface AiMob {

    MobAi ai();

    /** Mob.getWalkTargetValue: how much a random position is worth to it (the best of 10 tried is taken). */
    default float getWalkTargetValue(int x, int y, int z) {
        return 0.0F;
    }

    /** Mob.getMaxHeadXRot. */
    default int getMaxHeadXRot() {
        return 40;
    }

    /** Mob.getMaxHeadYRot. */
    default int getMaxHeadYRot() {
        return 75;
    }

    /** Mob.getHeadRotSpeed. */
    default int getHeadRotSpeed() {
        return 10;
    }
}
