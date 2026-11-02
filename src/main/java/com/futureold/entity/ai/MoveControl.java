package com.futureold.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;

/** 26.3's MoveControl: where the mob wants to go and how fast; a kind of control moves it there. */
public abstract class MoveControl {

    public enum Operation {
        WAIT,
        MOVE_TO,
        STRAFE,
        JUMPING
    }

    protected final MobAi ai;
    protected final EntityCreature mob;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;
    protected double speedModifier;
    protected Operation operation = Operation.WAIT;

    protected MoveControl(MobAi ai) {
        this.ai = ai;
        this.mob = ai.mob;
    }

    public boolean hasWanted() {
        return this.operation == Operation.MOVE_TO;
    }

    public double getSpeedModifier() {
        return this.speedModifier;
    }

    public void setWantedPosition(double x, double y, double z, double speedModifier) {
        this.wantedX = x;
        this.wantedY = y;
        this.wantedZ = z;
        this.speedModifier = speedModifier;
        if (this.operation != Operation.JUMPING) {
            this.operation = Operation.MOVE_TO;
        }
    }

    public abstract void tick();

    protected float rotlerp(float a, float b, float max) {
        float diff = MathHelper.wrapAngleTo180_float(b - a);
        if (diff > max) {
            diff = max;
        }
        if (diff < -max) {
            diff = -max;
        }
        float result = a + diff;
        if (result < 0.0F) {
            result += 360.0F;
        } else if (result > 360.0F) {
            result -= 360.0F;
        }
        return result;
    }

    /**
     * 26.3's FlyingMoveControl: turns toward the wanted place and flies there, up or down at the same speed (the
     * flying speed in the air, the walking one on the ground); a mob that hovers keeps its gravity off when it stops.
     */
    public static class Flying extends MoveControl {

        private final int maxTurn;
        private final boolean hoversInPlace;

        public Flying(MobAi ai, int maxTurn, boolean hoversInPlace) {
            super(ai);
            this.maxTurn = maxTurn;
            this.hoversInPlace = hoversInPlace;
        }

        @Override
        public void tick() {
            if (this.operation == Operation.MOVE_TO) {
                this.operation = Operation.WAIT;
                this.ai.noGravity = true;
                double xd = this.wantedX - this.mob.posX;
                double yd = this.wantedY - this.mob.posY;
                double zd = this.wantedZ - this.mob.posZ;
                double dd = xd * xd + yd * yd + zd * zd;
                if (dd < 2.5000003E-7F) {
                    this.ai.yya = 0.0F;
                    this.mob.setMoveForward(0.0F);
                    return;
                }
                float yRotD = (float) (Math.atan2(zd, xd) * 180.0F / (float) Math.PI) - 90.0F;
                this.mob.rotationYaw = rotlerp(this.mob.rotationYaw, yRotD, 90.0F);
                float speed;
                if (this.mob.onGround) {
                    speed = (float) (this.speedModifier * this.ai.movementSpeed());
                } else {
                    speed = (float) (this.speedModifier * this.ai.flyingSpeed);
                }
                this.ai.setSpeed(speed);
                double sd = Math.sqrt(xd * xd + zd * zd);
                if (Math.abs(yd) > 1.0E-5F || Math.abs(sd) > 1.0E-5F) {
                    float xRotD = (float) (-(Math.atan2(yd, sd) * 180.0F / (float) Math.PI));
                    this.ai.setXRot(rotlerp(this.mob.rotationPitch, xRotD, this.maxTurn));
                    this.ai.yya = yd > 0.0D ? speed : -speed;
                }
            } else {
                if (!this.hoversInPlace) {
                    this.ai.noGravity = false;
                }
                this.ai.yya = 0.0F;
                this.mob.setMoveForward(0.0F);
            }
        }
    }
}
