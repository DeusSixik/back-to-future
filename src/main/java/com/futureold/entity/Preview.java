package com.futureold.entity;

/**
 * A mob drawn outside the world (NEI's mob drops, compat/nei/MobDropsHandler), which no tick reaches: its looks at an
 * age, as its client ticks would make them while it idles where it lives; no world, sounds or particles. Mobs whose
 * models move by their age alone (ageInTicks) need none of it.
 */
public interface Preview {

    /** The looks at this age (ticks; fractional, the frame's). */
    void previewAt(float ticks);
}
