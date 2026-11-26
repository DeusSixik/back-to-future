package com.futureold.worldgen.joml;

/** Shim of JOML's {@code Math}: what Mth calls. */
public final class Math {

    private Math() {}

    public static float invsqrt(float x) {
        return 1.0F / (float) java.lang.Math.sqrt(x);
    }

    public static double invsqrt(double x) {
        return 1.0 / java.lang.Math.sqrt(x);
    }
}
