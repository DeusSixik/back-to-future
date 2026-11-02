package com.futureold.client.anim;

import org.lwjgl.util.vector.Vector3f;

/** 26.3's KeyframeAnimations: the keyframes' targets (a position's y is down; degrees to radians; a scale's change). */
public final class KeyframeAnimations {

    private KeyframeAnimations() {}

    public static Vector3f posVec(float x, float y, float z) {
        return new Vector3f(x, -y, z);
    }

    public static Vector3f degreeVec(float x, float y, float z) {
        return new Vector3f(
            x * (float) (Math.PI / 180.0D),
            y * (float) (Math.PI / 180.0D),
            z * (float) (Math.PI / 180.0D));
    }

    public static Vector3f scaleVec(double x, double y, double z) {
        return new Vector3f((float) (x - 1.0D), (float) (y - 1.0D), (float) (z - 1.0D));
    }
}
