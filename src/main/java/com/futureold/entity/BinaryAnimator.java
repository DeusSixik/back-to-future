package com.futureold.entity;

import net.minecraft.util.MathHelper;

/**
 * 26.3's BinaryAnimator: a factor from 0 to 1 that goes up a tick at a time while active and down while not, over
 * its length, eased (EasingType.LINEAR or IN_OUT_SINE, the only ones the mod's mobs use).
 */
public class BinaryAnimator {

    private final int animationLength;
    private final boolean inOutSine;
    private int ticks;
    private int ticksOld;

    /** BinaryAnimator(animationLength, EasingType.IN_OUT_SINE) when inOutSine, else LINEAR. */
    public BinaryAnimator(int animationLength, boolean inOutSine) {
        this.animationLength = animationLength;
        this.inOutSine = inOutSine;
    }

    public void tick(boolean active) {
        this.ticksOld = this.ticks;
        if (active) {
            if (this.ticks < this.animationLength) {
                this.ticks++;
            }
        } else if (this.ticks > 0) {
            this.ticks--;
        }
    }

    public float getFactor(float partialTicks) {
        float factor = (this.ticksOld + partialTicks * (this.ticks - this.ticksOld)) / this.animationLength;
        // Ease.inOutSine
        return this.inOutSine ? -(MathHelper.cos((float) Math.PI * factor) - 1.0F) / 2.0F : factor;
    }
}
