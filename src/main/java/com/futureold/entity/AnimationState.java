package com.futureold.entity;

/** 26.3's AnimationState: the tick an animation started at (on the client), or none. */
public class AnimationState {

    private static final int STOPPED = Integer.MIN_VALUE;
    private int startTick = STOPPED;

    public void start(int tickCount) {
        this.startTick = tickCount;
    }

    public void startIfStopped(int tickCount) {
        if (!isStarted()) {
            start(tickCount);
        }
    }

    public void animateWhen(boolean condition, int tickCount) {
        if (condition) {
            startIfStopped(tickCount);
        } else {
            stop();
        }
    }

    public void stop() {
        this.startTick = STOPPED;
    }

    /** fastForward: as if started the ticks earlier (at the time scale). */
    public void fastForward(int ticks, float timeScale) {
        if (isStarted()) {
            this.startTick -= (int) (ticks * timeScale);
        }
    }

    public long getTimeInMillis(float ageInTicks) {
        float timeInTicks = ageInTicks - this.startTick;
        return (long) (timeInTicks * 50.0F);
    }

    public boolean isStarted() {
        return this.startTick != STOPPED;
    }
}
