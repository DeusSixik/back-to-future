package com.futureold.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;

/**
 * 26.3's MoveControl: where the mob wants to go and how fast. A walker turns toward it (90 degrees a tick) and walks,
 * jumping when the place is higher than its step and near, or when it stands in a block shorter than its feet (not a
 * door nor a fence); kinds of control move otherwise.
 */
public class MoveControl {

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

    protected float strafeForwards;
    protected float strafeRight;

    public MoveControl(MobAi ai) {
        this.ai = ai;
        this.mob = ai.mob;
    }

    public boolean hasWanted() {
        return this.operation == Operation.MOVE_TO;
    }

    public double getSpeedModifier() {
        return this.speedModifier;
    }

    public double getWantedX() {
        return this.wantedX;
    }

    public double getWantedY() {
        return this.wantedY;
    }

    public double getWantedZ() {
        return this.wantedZ;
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

    public void strafe(float forwards, float right) {
        this.operation = Operation.STRAFE;
        this.strafeForwards = forwards;
        this.strafeRight = right;
        this.speedModifier = 0.25D;
    }

    public void tick() {
        if (this.operation == Operation.STRAFE) {
            float speed = (float) this.ai.movementSpeed();
            float speedModified = (float) this.speedModifier * speed;
            float xa = this.strafeForwards;
            float za = this.strafeRight;
            float dist = MathHelper.sqrt_float(xa * xa + za * za);
            if (dist < 1.0F) {
                dist = 1.0F;
            }
            dist = speedModified / dist;
            xa *= dist;
            za *= dist;
            float sin = MathHelper.sin(this.mob.rotationYaw * (float) (Math.PI / 180.0D));
            float cos = MathHelper.cos(this.mob.rotationYaw * (float) (Math.PI / 180.0D));
            float dx = xa * cos - za * sin;
            float dz = za * cos + xa * sin;
            if (!isWalkable(dx, dz)) {
                this.strafeForwards = 1.0F;
                this.strafeRight = 0.0F;
            }
            this.ai.setSpeed(speedModified);
            this.mob.moveForward = this.strafeForwards;
            this.mob.moveStrafing = this.strafeRight;
            this.operation = Operation.WAIT;
        } else if (this.operation == Operation.MOVE_TO) {
            this.operation = Operation.WAIT;
            double xd = this.wantedX - this.mob.posX;
            double zd = this.wantedZ - this.mob.posZ;
            double yd = this.wantedY - this.mob.posY;
            double dd = xd * xd + yd * yd + zd * zd;
            if (dd < 2.5000003E-7F) {
                this.mob.setMoveForward(0.0F);
                return;
            }
            float yRotD = (float) (Math.atan2(zd, xd) * 180.0F / (float) Math.PI) - 90.0F;
            this.mob.rotationYaw = rotlerp(this.mob.rotationYaw, yRotD, 90.0F);
            this.ai.setSpeed((float) (this.speedModifier * this.ai.movementSpeed()));
            int x = MathHelper.floor_double(this.mob.posX);
            int y = MathHelper.floor_double(this.mob.posY);
            int z = MathHelper.floor_double(this.mob.posZ);
            Block block = this.mob.worldObj.getBlock(x, y, z);
            double top = WalkNodeEvaluator.collisionTop(this.mob.worldObj, x, y, z);
            if (yd > this.mob.stepHeight && xd * xd + zd * zd < Math.max(1.0F, this.mob.width)
                || !Double.isNaN(top) && this.mob.posY < top
                    && !(block instanceof BlockDoor)
                    && !(block instanceof BlockFence)) {
                this.ai.jump();
                this.operation = Operation.JUMPING;
            }
        } else if (this.operation == Operation.JUMPING) {
            this.ai.setSpeed((float) (this.speedModifier * this.ai.movementSpeed()));
            if (this.mob.onGround || this.mob.isInWater() || this.mob.handleLavaMovement()) {
                this.operation = Operation.WAIT;
            }
        } else {
            this.mob.setMoveForward(0.0F);
        }
    }

    /** The cell the strafe goes to is one to walk on. */
    private boolean isWalkable(float dx, float dz) {
        PathNavigation nav = this.ai.navigation;
        if (nav != null) {
            return nav.getNodeEvaluator()
                .getPathType(
                    this.mob.worldObj,
                    MathHelper.floor_double(this.mob.posX + dx),
                    MathHelper.floor_double(this.mob.posY),
                    MathHelper.floor_double(this.mob.posZ + dz))
                == PathType.WALKABLE;
        }
        return true;
    }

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

    /**
     * 26.3's SmoothSwimmingMoveControl: in water it swims toward the wanted place, its body and head turned with it
     * (the turn's most a tick) and its pitch toward it (5 degrees a tick, within the most), at the in-water part of its
     * speed; out of water at the other part, slower as it has more to turn; buoyed a little in water if it has
     * gravity. Without a path it stops.
     */
    public static class SmoothSwimming extends MoveControl {

        private final int maxTurnX;
        private final int maxTurnY;
        private final float inWaterSpeedModifier;
        private final float outsideWaterSpeedModifier;
        private final boolean applyGravity;

        public SmoothSwimming(MobAi ai, int maxTurnX, int maxTurnY, float inWaterSpeedModifier,
            float outsideWaterSpeedModifier, boolean applyGravity) {
            super(ai);
            this.maxTurnX = maxTurnX;
            this.maxTurnY = maxTurnY;
            this.inWaterSpeedModifier = inWaterSpeedModifier;
            this.outsideWaterSpeedModifier = outsideWaterSpeedModifier;
            this.applyGravity = applyGravity;
        }

        @Override
        public void tick() {
            if (this.applyGravity && this.mob.isInWater()) {
                this.mob.motionY += 0.005D;
            }
            if (this.operation == Operation.MOVE_TO && !this.ai.navigation.isDone()) {
                double xd = this.wantedX - this.mob.posX;
                double yd = this.wantedY - this.mob.posY;
                double zd = this.wantedZ - this.mob.posZ;
                double dd = xd * xd + yd * yd + zd * zd;
                if (dd < 2.5000003E-7F) {
                    this.mob.moveForward = 0.0F;
                } else {
                    float yRotD = (float) (Math.atan2(zd, xd) * 180.0F / (float) Math.PI) - 90.0F;
                    this.mob.rotationYaw = rotlerp(this.mob.rotationYaw, yRotD, this.maxTurnY);
                    this.mob.renderYawOffset = this.mob.rotationYaw;
                    this.mob.rotationYawHead = this.mob.rotationYaw;
                    float speed = (float) (this.speedModifier * this.ai.movementSpeed());
                    if (this.mob.isInWater()) {
                        this.ai.setSpeed(speed * this.inWaterSpeedModifier);
                        double sqrt = Math.sqrt(xd * xd + zd * zd);
                        if (Math.abs(yd) > 1.0E-5F || Math.abs(sqrt) > 1.0E-5F) {
                            float xRotD = -((float) (Math.atan2(yd, sqrt) * 180.0F / (float) Math.PI));
                            xRotD = MathHelper.clamp_float(MobAi.wrapDegrees(xRotD), -this.maxTurnX, this.maxTurnX);
                            this.ai.setXRot(MobAi.rotateTowards(this.mob.rotationPitch, xRotD, 5.0F));
                        }
                        float cos = MathHelper.cos(this.mob.rotationPitch * (float) (Math.PI / 180.0D));
                        float sin = MathHelper.sin(this.mob.rotationPitch * (float) (Math.PI / 180.0D));
                        this.mob.moveForward = cos * speed;
                        this.ai.yya = -sin * speed;
                    } else {
                        float leftToTurn = Math.abs(MobAi.wrapDegrees(this.mob.rotationYaw - yRotD));
                        float turningSpeedFactor = 1.0F
                            - MathHelper.clamp_float((leftToTurn - 10.0F) / 50.0F, 0.0F, 1.0F);
                        this.ai.setSpeed(speed * this.outsideWaterSpeedModifier * turningSpeedFactor);
                    }
                }
            } else {
                this.ai.setSpeed(0.0F);
                this.mob.moveStrafing = 0.0F;
                this.ai.yya = 0.0F;
                this.mob.moveForward = 0.0F;
            }
        }
    }
}
