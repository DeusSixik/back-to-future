package com.futureold.client.anim;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.lwjgl.util.vector.Vector3f;

import com.futureold.entity.AnimationState;

/** 26.3's KeyframeAnimation: a definition bound to a model's parts, which it poses for a time since its start. */
public final class KeyframeAnimation {

    private final AnimationDefinition definition;
    private final List<Entry> entries;

    private KeyframeAnimation(AnimationDefinition definition, List<Entry> entries) {
        this.definition = definition;
        this.entries = entries;
    }

    static KeyframeAnimation bake(ModelPart root, AnimationDefinition definition) {
        List<Entry> entries = new ArrayList<>();
        Map<String, ModelPart> parts = root.partLookup();
        for (Map.Entry<String, List<AnimationChannel>> e : definition.boneAnimations.entrySet()) {
            ModelPart part = parts.get(e.getKey());
            if (part == null) {
                throw new IllegalArgumentException("Cannot animate " + e.getKey() + ", which does not exist in model");
            }
            for (AnimationChannel channel : e.getValue()) {
                entries.add(new Entry(part, channel.target, channel.keyframes));
            }
        }
        return new KeyframeAnimation(definition, entries);
    }

    public void apply(AnimationState state, float ageInTicks) {
        apply(state, ageInTicks, 1.0F);
    }

    public void apply(AnimationState state, float ageInTicks, float speedFactor) {
        if (state.isStarted()) {
            apply((long) (state.getTimeInMillis(ageInTicks) * speedFactor), 1.0F);
        }
    }

    public void applyWalk(float animationPos, float animationSpeed, float speedFactor, float scaleFactor) {
        long time = (long) (animationPos * 50.0F * speedFactor);
        float scale = Math.min(animationSpeed * scaleFactor, 1.0F);
        apply(time, scale);
    }

    public void apply(long millisSinceStart, float targetScale) {
        float seconds = millisSinceStart / 1000.0F;
        if (this.definition.looping) {
            seconds %= this.definition.lengthInSeconds;
        }
        Vector3f scratch = new Vector3f();
        for (Entry entry : this.entries) {
            entry.apply(seconds, targetScale, scratch);
        }
    }

    private static final class Entry {

        private final ModelPart part;
        private final AnimationChannel.Target target;
        private final Keyframe[] keyframes;

        Entry(ModelPart part, AnimationChannel.Target target, Keyframe[] keyframes) {
            this.part = part;
            this.target = target;
            this.keyframes = keyframes;
        }

        void apply(float secondsSinceStart, float targetScale, Vector3f scratch) {
            int prev = Math.max(0, binarySearch(secondsSinceStart) - 1);
            int next = Math.min(this.keyframes.length - 1, prev + 1);
            Keyframe previousFrame = this.keyframes[prev];
            Keyframe nextFrame = this.keyframes[next];
            float delta = secondsSinceStart - previousFrame.timestamp;
            float alpha = next != prev
                ? Math.max(0.0F, Math.min(1.0F, delta / (nextFrame.timestamp - previousFrame.timestamp)))
                : 0.0F;
            nextFrame.interpolation.apply(scratch, alpha, this.keyframes, prev, next, targetScale);
            this.target.apply(this.part, scratch);
        }

        /** Mth.binarySearch: the first keyframe at or after the time (their count if none). */
        private int binarySearch(float seconds) {
            int from = 0;
            int len = this.keyframes.length;
            while (len > 0) {
                int half = len / 2;
                int middle = from + half;
                if (seconds <= this.keyframes[middle].timestamp) {
                    len = half;
                } else {
                    from = middle + 1;
                    len -= half + 1;
                }
            }
            return from;
        }
    }
}
