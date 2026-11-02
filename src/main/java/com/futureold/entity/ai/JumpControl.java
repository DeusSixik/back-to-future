package com.futureold.entity.ai;

/** 26.3's JumpControl: a jump asked for during the AI step makes the mob jump (its jumping flag) for that tick. */
public class JumpControl {

    protected final MobAi ai;
    protected boolean jump;

    public JumpControl(MobAi ai) {
        this.ai = ai;
    }

    public void jump() {
        this.jump = true;
    }

    public void tick() {
        this.ai.jumping = this.jump;
        this.jump = false;
    }
}
