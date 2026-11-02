package com.futureold.client.anim;

import org.lwjgl.util.vector.Vector3f;

/** 26.3's AnimationChannel: the keyframes of one of a part's targets (position, rotation, scale). */
public final class AnimationChannel {

    final Target target;
    final Keyframe[] keyframes;

    public AnimationChannel(Target target, Keyframe... keyframes) {
        this.target = target;
        this.keyframes = keyframes;
    }

    public interface Target {

        void apply(ModelPart part, Vector3f target);
    }

    public static final class Targets {

        public static final Target POSITION = ModelPart::offsetPos;
        public static final Target ROTATION = ModelPart::offsetRotation;
        public static final Target SCALE = ModelPart::offsetScale;

        private Targets() {}
    }

    public interface Interpolation {

        Vector3f apply(Vector3f vector, float alpha, Keyframe[] keyframes, int prev, int next, float targetScale);
    }

    public static final class Interpolations {

        public static final Interpolation LINEAR = (vector, alpha, keyframes, prev, next, targetScale) -> {
            Vector3f p0 = keyframes[prev].postTarget;
            Vector3f p1 = keyframes[next].preTarget;
            vector.set(
                (p0.x + (p1.x - p0.x) * alpha) * targetScale,
                (p0.y + (p1.y - p0.y) * alpha) * targetScale,
                (p0.z + (p1.z - p0.z) * alpha) * targetScale);
            return vector;
        };
        public static final Interpolation CATMULLROM = (vector, alpha, keyframes, prev, next, targetScale) -> {
            Vector3f p0 = keyframes[Math.max(0, prev - 1)].postTarget;
            Vector3f p1 = keyframes[prev].postTarget;
            Vector3f p2 = keyframes[next].postTarget;
            Vector3f p3 = keyframes[Math.min(keyframes.length - 1, next + 1)].postTarget;
            vector.set(
                catmullrom(alpha, p0.x, p1.x, p2.x, p3.x) * targetScale,
                catmullrom(alpha, p0.y, p1.y, p2.y, p3.y) * targetScale,
                catmullrom(alpha, p0.z, p1.z, p2.z, p3.z) * targetScale);
            return vector;
        };

        private Interpolations() {}

        /** Mth.catmullrom. */
        static float catmullrom(float alpha, float p0, float p1, float p2, float p3) {
            return 0.5F * (2.0F * p1 + (p2 - p0) * alpha
                + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * alpha * alpha
                + (3.0F * p1 - p0 - 3.0F * p2 + p3) * alpha * alpha * alpha);
        }
    }
}
