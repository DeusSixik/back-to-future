package com.futureold.entity.ai.brain;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

/** 26.3's WalkTarget: where to walk, how fast, and how near is near enough (by Manhattan distance). */
public final class WalkTarget {

    private final PositionTracker target;
    private final float speedModifier;
    private final int closeEnoughDist;

    public WalkTarget(PositionTracker target, float speedModifier, int closeEnoughDist) {
        this.target = target;
        this.speedModifier = speedModifier;
        this.closeEnoughDist = closeEnoughDist;
    }

    /** To the block of a point. */
    public WalkTarget(Vec3 target, float speedModifier, int closeEnoughDist) {
        this(
            new PositionTracker.BlockPosTracker(
                net.minecraft.util.MathHelper.floor_double(target.xCoord),
                net.minecraft.util.MathHelper.floor_double(target.yCoord),
                net.minecraft.util.MathHelper.floor_double(target.zCoord)),
            speedModifier,
            closeEnoughDist);
    }

    public WalkTarget(Entity target, float speedModifier, int closeEnoughDist) {
        this(new PositionTracker.EntityTracker(target, false), speedModifier, closeEnoughDist);
    }

    public PositionTracker getTarget() {
        return this.target;
    }

    public float getSpeedModifier() {
        return this.speedModifier;
    }

    public int getCloseEnoughDist() {
        return this.closeEnoughDist;
    }
}
