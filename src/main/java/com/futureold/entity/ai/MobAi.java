package com.futureold.entity.ai;

import java.util.EnumMap;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

/**
 * What 26.3's Mob holds for its AI, for a 1.7.10 creature: the goal and target selectors, the move and look controls,
 * the navigation, the malus of each path type, and the inputs the controls give its travel (the forward one is
 * 1.7.10's moveForward). The creature calls {@link #serverAiStep} from its updateAITasks, in 26.3's order.
 */
public final class MobAi {

    public final EntityCreature mob;
    public final AiMob owner;
    public final GoalSelector goalSelector = new GoalSelector();
    public final GoalSelector targetSelector = new GoalSelector();
    public MoveControl moveControl;
    public LookControl lookControl;
    public PathNavigation navigation;
    public JumpControl jumpControl = new JumpControl(this);
    private final EnumMap<PathType, Float> malus = new EnumMap<>(PathType.class);
    /** The vertical input (26.3's yya). */
    public float yya;
    /** Attributes 1.7.10 has none of. */
    public double flyingSpeed;
    /** 26.3's noGravity (FlyingMoveControl sets it). */
    public boolean noGravity;
    /** 26.3's LivingEntity.jumping (the mob copies it to 1.7.10's isJumping). */
    public boolean jumping;
    private DamageSource lastDamageSource;
    private long lastDamageStamp;
    /**
     * Its own navigation and move control while it rides a mob it controls: then {@link #navigation} and
     * {@link #moveControl} are the vehicle's (Mob.getNavigation, getMoveControl), its goals steering the vehicle.
     */
    private PathNavigation ownNavigation;
    private MoveControl ownMoveControl;

    public MobAi(AiMob owner) {
        this.owner = owner;
        this.mob = (EntityCreature) owner;
    }

    public void setPathfindingMalus(PathType type, float value) {
        this.malus.put(type, value);
    }

    public float getPathfindingMalus(PathType type) {
        Float m = this.malus.get(type);
        return m == null ? type.malus : m;
    }

    public double movementSpeed() {
        return this.mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getAttributeValue();
    }

    public double followRange() {
        return this.mob.getEntityAttribute(SharedMonsterAttributes.followRange)
            .getAttributeValue();
    }

    /** Mob.setSpeed: the speed, and the forward input. */
    public void setSpeed(float speed) {
        this.mob.setAIMoveSpeed(speed);
    }

    public float getSpeed() {
        return this.mob.getAIMoveSpeed();
    }

    /** JumpControl.jump: the mob jumps on its next AI step. */
    public void jump() {
        this.jumpControl.jump();
    }

    /** The mob was hurt by this (26.3's lastDamageSource, which 1.7.10 does not keep): the mob calls it. */
    public void hurtBy(DamageSource source) {
        this.lastDamageSource = source;
        this.lastDamageStamp = this.mob.worldObj.getTotalWorldTime();
    }

    /** LivingEntity.getLastDamageSource: what hurt it within 2 s. */
    public DamageSource getLastDamageSource() {
        return this.mob.worldObj.getTotalWorldTime() - this.lastDamageStamp > 40L ? null : this.lastDamageSource;
    }

    /** Mob.getMaxFallDistance: 3, and with a target as much more as it has health over a third (less on easy). */
    public int getMaxFallDistance() {
        if (getTarget() == null) {
            return 3;
        }
        int sacrifice = (int) (this.mob.getHealth() - this.mob.getMaxHealth() * 0.33F);
        sacrifice -= (3 - this.mob.worldObj.difficultySetting.getDifficultyId()) * 4;
        if (sacrifice < 0) {
            sacrifice = 0;
        }
        return MathHelper.floor_float(sacrifice + 3.0F);
    }

    /** Mob.getTarget: none that is a creative player. */
    public EntityLivingBase getTarget() {
        EntityLivingBase t = this.mob.getAttackTarget();
        if (t instanceof EntityPlayer && ((EntityPlayer) t).capabilities.disableDamage) {
            return null;
        }
        return t;
    }

    public void setTarget(EntityLivingBase target) {
        this.mob.setAttackTarget(
            target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage ? null : target);
    }

    /**
     * Entity.getControlledVehicle of a mob of the port: the one it rides, when that is a mob of the port whose
     * controlling passenger it is (AiMob.getControllingPassenger).
     */
    public MobAi controlledVehicle() {
        net.minecraft.entity.Entity v = this.mob.ridingEntity;
        if (v instanceof AiMob && ((AiMob) v).getControllingPassenger() == this.mob) {
            return ((AiMob) v).ai();
        }
        return null;
    }

    /**
     * Mob.getNavigation and getMoveControl: while it controls a vehicle of the port, its goals use the vehicle's (the
     * vehicle ticks them); its own are back once it gets off.
     */
    public void updateControlledVehicle() {
        MobAi vehicle = controlledVehicle();
        if (vehicle != null) {
            if (this.ownNavigation == null) {
                this.ownNavigation = this.navigation;
                this.ownMoveControl = this.moveControl;
            }
            this.navigation = vehicle.navigation;
            this.moveControl = vehicle.moveControl;
        } else if (this.ownNavigation != null) {
            this.navigation = this.ownNavigation;
            this.moveControl = this.ownMoveControl;
            this.ownNavigation = null;
            this.ownMoveControl = null;
        }
    }

    /** Mob.serverAiStep, with the mob's customServerAiStep where 26.3 calls it. */
    public void serverAiStep(Runnable customServerAiStep) {
        updateControlledVehicle();
        boolean noController = !(this.mob.riddenByEntity instanceof EntityLiving);
        this.goalSelector.setControlFlag(Goal.MOVE, noController);
        this.goalSelector.setControlFlag(Goal.JUMP, noController);
        this.goalSelector.setControlFlag(Goal.LOOK, noController);
        this.mob.getEntitySenses()
            .clearSensingCache();
        int idBasedTickCount = this.mob.ticksExisted + this.mob.getEntityId();
        if (idBasedTickCount % 2 != 0 && this.mob.ticksExisted > 1) {
            this.targetSelector.tickRunningGoals(false);
            this.goalSelector.tickRunningGoals(false);
        } else {
            this.targetSelector.tick();
            this.goalSelector.tick();
        }
        // its own navigation and move control (Mob's fields; a vehicle it controls ticks its own)
        (this.ownNavigation != null ? this.ownNavigation : this.navigation).tick();
        customServerAiStep.run();
        (this.ownMoveControl != null ? this.ownMoveControl : this.moveControl).tick();
        this.lookControl.tick();
        this.jumpControl.tick();
    }

    /**
     * Mob.doHurtTarget without a weapon: its attack damage dealt as a mob (knockback 0, the attribute's default), the
     * target its last hurt mob; true if it was hurt.
     */
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        float dmg = (float) this.mob.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getAttributeValue();
        boolean wasHurt = target.attackEntityFrom(DamageSource.causeMobDamage(this.mob), dmg);
        if (wasHurt) {
            this.mob.setLastAttacker(target);
        }
        return wasHurt;
    }

    /** Entity.setXRot: kept within -90 and 90 (a turn past 0 comes as 360 less, so it ends at 90). */
    public void setXRot(float xRot) {
        this.mob.rotationPitch = MathHelper.clamp_float(xRot % 360.0F, -90.0F, 90.0F);
    }

    // ------------------------------------------------------------------ 26.3's Mth

    public static float wrapDegrees(float a) {
        return MathHelper.wrapAngleTo180_float(a);
    }

    /** Control.rotateTowards. */
    public static float rotateTowards(float from, float to, float maxDelta) {
        float delta = wrapDegrees(to - from);
        return from + MathHelper.clamp_float(delta, -maxDelta, maxDelta);
    }

    /** Mth.rotateIfNecessary. */
    public static float rotateIfNecessary(float base, float target, float max) {
        float delta = wrapDegrees(target - base);
        return target - MathHelper.clamp_float(delta, -max, max);
    }
}
