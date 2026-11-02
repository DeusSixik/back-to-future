package com.futureold.client.anim;

import org.lwjgl.util.vector.Vector3f;

/** 26.3's Keyframe: at a time (seconds), the target before and after it and how the way to it is eased. */
public final class Keyframe {

    final float timestamp;
    final Vector3f preTarget;
    final Vector3f postTarget;
    final AnimationChannel.Interpolation interpolation;

    public Keyframe(float timestamp, Vector3f preTarget, Vector3f postTarget,
        AnimationChannel.Interpolation interpolation) {
        this.timestamp = timestamp;
        this.preTarget = preTarget;
        this.postTarget = postTarget;
        this.interpolation = interpolation;
    }

    public Keyframe(float timestamp, Vector3f target, AnimationChannel.Interpolation interpolation) {
        this(timestamp, target, target, interpolation);
    }
}
