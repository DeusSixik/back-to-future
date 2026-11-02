package com.futureold.entity.ai;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;

/** 26.3's common goals, and TargetingConditions, for mobs run by {@link MobAi}. */
public final class Goals {

    private Goals() {}

    // ------------------------------------------------------------------ targeting

    /** Mob.canAttack: not a ghast, nor a player in peaceful, in creative or dead. */
    public static boolean canAttack(EntityLivingBase target) {
        if (target instanceof EntityGhast) {
            return false;
        }
        if (target instanceof EntityPlayer && target.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            return false;
        }
        return canBeSeenAsEnemy(target);
    }

    private static boolean canBeSeenAsEnemy(EntityLivingBase target) {
        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage) {
            return false;
        }
        return !target.isEntityInvulnerable() && target.isEntityAlive();
    }

    /** TargetingConditions.test (range 0: any distance). */
    public static boolean test(MobAi ai, EntityLivingBase target, boolean combat, double range, boolean checkLineOfSight,
        boolean testInvisible, Predicate<EntityLivingBase> selector) {
        EntityCreature mob = ai.mob;
        if (mob == target || !target.isEntityAlive()) {
            return false;
        }
        if (selector != null && !selector.test(target)) {
            return false;
        }
        if (combat && (!canAttack(target) || mob.isOnSameTeam(target))) {
            return false;
        }
        if (range > 0.0D) {
            double modifier = testInvisible ? visibilityPercent(target) : 1.0D;
            double visibilityDistance = Math.max(range * modifier, 2.0D);
            if (mob.getDistanceSq(target.posX, target.posY, target.posZ) > visibilityDistance * visibilityDistance) {
                return false;
            }
        }
        return !checkLineOfSight || mob.getEntitySenses()
            .canSee(target);
    }

    /** LivingEntity.getVisibilityPercent: less when sneaking, much less invisible with little armor. */
    private static double visibilityPercent(EntityLivingBase target) {
        double v = 1.0D;
        if (target.isSneaking()) {
            v *= 0.8D;
        }
        if (target.isInvisible()) {
            float cover = target instanceof EntityPlayer ? ((EntityPlayer) target).getArmorVisibility() : 0.0F;
            if (cover < 0.1F) {
                cover = 0.1F;
            }
            v *= 0.7D * cover;
        }
        return v;
    }

    /** The nearest player the conditions allow (from the mob's eyes). */
    public static EntityPlayer nearestPlayer(MobAi ai, boolean combat, double range, boolean checkLineOfSight,
        boolean testInvisible, Predicate<EntityLivingBase> selector) {
        EntityCreature mob = ai.mob;
        double eyeY = LookControl.eyeY(mob);
        EntityPlayer best = null;
        double bestDist = -1.0D;
        for (Object o : mob.worldObj.playerEntities) {
            EntityPlayer p = (EntityPlayer) o;
            if (test(ai, p, combat, range, checkLineOfSight, testInvisible, selector)) {
                double d = p.getDistanceSq(mob.posX, eyeY, mob.posZ);
                if (bestDist == -1.0D || d < bestDist) {
                    bestDist = d;
                    best = p;
                }
            }
        }
        return best;
    }

    /** Mob.isWithinMeleeAttackRange: its box grown by about 0.83 sideways meets the target's. */
    public static boolean isWithinMeleeAttackRange(EntityCreature mob, EntityLivingBase target) {
        double reach = Math.sqrt(2.04F) - 0.6F;
        return mob.boundingBox.expand(reach, 0.0D, reach)
            .intersectsWith(target.boundingBox);
    }

    // ------------------------------------------------------------------ goals

    /** 26.3's MeleeAttackGoal: goes after its target and hits it when in reach, once a second. */
    public static class MeleeAttack extends Goal {

        protected final MobAi ai;
        protected final EntityCreature mob;
        private final double speedModifier;
        private final boolean followingTargetEvenIfNotSeen;
        private Path path;
        private double pathedTargetX;
        private double pathedTargetY;
        private double pathedTargetZ;
        private int ticksUntilNextPathRecalculation;
        private int ticksUntilNextAttack;
        private long lastCanUseCheck;

        public MeleeAttack(MobAi ai, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            this.ai = ai;
            this.mob = ai.mob;
            this.speedModifier = speedModifier;
            this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
            setFlags(MOVE | LOOK);
        }

        @Override
        public boolean canUse() {
            long time = this.mob.worldObj.getTotalWorldTime();
            if (time - this.lastCanUseCheck < 20L) {
                return false;
            }
            this.lastCanUseCheck = time;
            EntityLivingBase target = this.ai.getTarget();
            if (target == null || !target.isEntityAlive()) {
                return false;
            }
            this.path = this.ai.navigation.createPath(target, 0);
            return this.path != null || isWithinMeleeAttackRange(this.mob, target);
        }

        @Override
        public boolean canContinueToUse() {
            EntityLivingBase target = this.ai.getTarget();
            if (target == null || !target.isEntityAlive()) {
                return false;
            }
            if (!this.followingTargetEvenIfNotSeen) {
                return !this.ai.navigation.isDone();
            }
            if (!this.mob.isWithinHomeDistance(
                net.minecraft.util.MathHelper.floor_double(target.posX),
                net.minecraft.util.MathHelper.floor_double(target.posY),
                net.minecraft.util.MathHelper.floor_double(target.posZ))) {
                return false;
            }
            return !(target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage);
        }

        @Override
        public void start() {
            this.ai.navigation.moveTo(this.path, this.speedModifier);
            this.ticksUntilNextPathRecalculation = 0;
            this.ticksUntilNextAttack = 0;
        }

        @Override
        public void stop() {
            EntityLivingBase target = this.ai.getTarget();
            if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage) {
                this.ai.setTarget(null);
            }
            this.ai.navigation.stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            EntityLivingBase target = this.ai.getTarget();
            if (target == null) {
                return;
            }
            this.ai.lookControl.setLookAt(target, 30.0F, 30.0F);
            this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
            if ((this.followingTargetEvenIfNotSeen || this.mob.getEntitySenses()
                .canSee(target)) && this.ticksUntilNextPathRecalculation <= 0
                && (this.pathedTargetX == 0.0D && this.pathedTargetY == 0.0D && this.pathedTargetZ == 0.0D
                    || target.getDistanceSq(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0D
                    || this.mob.getRNG()
                        .nextFloat() < 0.05F)) {
                this.pathedTargetX = target.posX;
                this.pathedTargetY = target.boundingBox.minY;
                this.pathedTargetZ = target.posZ;
                this.ticksUntilNextPathRecalculation = 4 + this.mob.getRNG()
                    .nextInt(7);
                double targetDistanceSqr = this.mob.getDistanceSqToEntity(target);
                if (targetDistanceSqr > 1024.0D) {
                    this.ticksUntilNextPathRecalculation += 10;
                } else if (targetDistanceSqr > 256.0D) {
                    this.ticksUntilNextPathRecalculation += 5;
                }
                if (!this.ai.navigation.moveTo(target, 0, this.speedModifier)) {
                    this.ticksUntilNextPathRecalculation += 15;
                }
                this.ticksUntilNextPathRecalculation = adjustedTickDelay(this.ticksUntilNextPathRecalculation);
            }
            this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
            if (this.ticksUntilNextAttack <= 0 && isWithinMeleeAttackRange(this.mob, target)
                && this.mob.getEntitySenses()
                    .canSee(target)) {
                this.ticksUntilNextAttack = adjustedTickDelay(20);
                this.mob.swingItem();
                this.mob.attackEntityAsMob(target);
            }
        }
    }

    /** 26.3's TemptGoal: follows a player holding its food, from the tempt range (10), stopping 2.5 away. */
    public static class Tempt extends Goal {

        private final MobAi ai;
        private final double speedModifier;
        private final Predicate<ItemStack> items;
        private final double stopDistance = 2.5D;
        private EntityPlayer player;
        private int calmDown;

        public Tempt(MobAi ai, double speedModifier, Predicate<ItemStack> items) {
            this.ai = ai;
            this.speedModifier = speedModifier;
            this.items = items;
            setFlags(MOVE | LOOK);
        }

        @Override
        public boolean canUse() {
            if (this.calmDown > 0) {
                this.calmDown--;
                return false;
            }
            this.player = nearestPlayer(this.ai, false, 10.0D, false, true, p -> {
                ItemStack held = ((EntityPlayer) p).getHeldItem();
                return held != null && this.items.test(held);
            });
            return this.player != null;
        }

        @Override
        public void start() {}

        @Override
        public void stop() {
            this.player = null;
            this.ai.navigation.stop();
            this.calmDown = reducedTickDelay(100);
        }

        @Override
        public void tick() {
            this.ai.lookControl
                .setLookAt(this.player, this.ai.owner.getMaxHeadYRot() + 20, this.ai.owner.getMaxHeadXRot());
            if (this.ai.mob.getDistanceSqToEntity(this.player) < this.stopDistance * this.stopDistance) {
                this.ai.navigation.stop();
            } else {
                this.ai.navigation.moveTo(this.player, this.speedModifier);
            }
        }
    }

    /** 26.3's BreedGoal: an animal in love goes to another of its kind in love within 8 and, after 3 s, breeds. */
    public static class Breed extends Goal {

        private final MobAi ai;
        private final EntityAnimal animal;
        private final double speedModifier;
        private EntityAnimal partner;
        private int loveTime;

        public Breed(MobAi ai, double speedModifier) {
            this.ai = ai;
            this.animal = (EntityAnimal) ai.mob;
            this.speedModifier = speedModifier;
            setFlags(MOVE | LOOK);
        }

        @Override
        public boolean canUse() {
            if (!this.animal.isInLove()) {
                return false;
            }
            this.partner = getFreePartner();
            return this.partner != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.partner.isEntityAlive() && this.partner.isInLove() && this.loveTime < 60;
        }

        @Override
        public void stop() {
            this.partner = null;
            this.loveTime = 0;
        }

        @Override
        public void tick() {
            this.ai.lookControl.setLookAt(this.partner, 10.0F, this.ai.owner.getMaxHeadXRot());
            this.ai.navigation.moveTo(this.partner, this.speedModifier);
            this.loveTime++;
            if (this.loveTime >= adjustedTickDelay(60) && this.animal.getDistanceSqToEntity(this.partner) < 9.0D) {
                spawnChildFromBreeding(this.animal, this.partner);
            }
        }

        private EntityAnimal getFreePartner() {
            List<?> animals = this.animal.worldObj
                .getEntitiesWithinAABB(this.animal.getClass(), this.animal.boundingBox.expand(8.0D, 8.0D, 8.0D));
            double dist = Double.MAX_VALUE;
            EntityAnimal best = null;
            for (Object o : animals) {
                EntityAnimal other = (EntityAnimal) o;
                if (other != this.animal && other.isEntityAlive() && this.animal.canMateWith(other)
                    && this.animal.getDistanceSqToEntity(other) < dist) {
                    best = other;
                    dist = this.animal.getDistanceSqToEntity(other);
                }
            }
            return best;
        }
    }

    /** Animal.spawnChildFromBreeding: a baby at the parent, the parents' 5 min wait, hearts, 1 to 7 experience. */
    public static void spawnChildFromBreeding(EntityAnimal parent, EntityAnimal partner) {
        EntityAgeable child = parent.createChild(partner);
        if (child != null) {
            child.setGrowingAge(-24000);
            child.setLocationAndAngles(parent.posX, parent.posY, parent.posZ, 0.0F, 0.0F);
        }
        parent.setGrowingAge(6000);
        partner.setGrowingAge(6000);
        parent.resetInLove();
        partner.resetInLove();
        parent.worldObj.setEntityState(parent, (byte) 18);
        if (child != null) {
            parent.worldObj.spawnEntityInWorld(child);
        }
        if (parent.worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobLoot")) {
            parent.worldObj.spawnEntityInWorld(
                new EntityXPOrb(
                    parent.worldObj,
                    parent.posX,
                    parent.posY,
                    parent.posZ,
                    parent.getRNG()
                        .nextInt(7) + 1));
        }
    }

    /** 26.3's FollowParentGoal: a baby goes to the nearest grown one of its kind (8 about, 4 up and down). */
    public static class FollowParent extends Goal {

        private final MobAi ai;
        private final EntityAgeable animal;
        private final double speedModifier;
        private EntityAgeable parent;
        private int timeToRecalcPath;

        public FollowParent(MobAi ai, double speedModifier) {
            this.ai = ai;
            this.animal = (EntityAgeable) ai.mob;
            this.speedModifier = speedModifier;
        }

        @Override
        public boolean canUse() {
            if (this.animal.getGrowingAge() >= 0) {
                return false;
            }
            List<?> parents = this.animal.worldObj
                .getEntitiesWithinAABB(this.animal.getClass(), this.animal.boundingBox.expand(8.0D, 4.0D, 8.0D));
            EntityAgeable closest = null;
            double closestDistSqr = Double.MAX_VALUE;
            for (Object o : parents) {
                EntityAgeable p = (EntityAgeable) o;
                if (p.getGrowingAge() >= 0) {
                    double d = this.animal.getDistanceSqToEntity(p);
                    if (!(d > closestDistSqr)) {
                        closestDistSqr = d;
                        closest = p;
                    }
                }
            }
            if (closest == null || closestDistSqr < 9.0D) {
                return false;
            }
            this.parent = closest;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.animal.getGrowingAge() >= 0 || !this.parent.isEntityAlive()) {
                return false;
            }
            double d = this.animal.getDistanceSqToEntity(this.parent);
            return !(d < 9.0D) && !(d > 256.0D);
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
        }

        @Override
        public void stop() {
            this.parent = null;
        }

        @Override
        public void tick() {
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = adjustedTickDelay(10);
                this.ai.navigation.moveTo(this.parent, this.speedModifier);
            }
        }
    }

    /** 26.3's FloatGoal: in water deeper than the mob's jump threshold, or lava, it jumps 4 ticks in 5. */
    public static class Float extends Goal {

        private final MobAi ai;

        public Float(MobAi ai) {
            this.ai = ai;
            setFlags(JUMP);
            ai.navigation.setCanFloat(true);
        }

        @Override
        public boolean canUse() {
            EntityCreature mob = this.ai.mob;
            // getFluidJumpThreshold: none for mobs whose eyes are lower than 0.4
            double threshold = mob.getEyeHeight() < 0.4F ? 0.0D : 0.4D;
            return waterHeight(mob) > threshold || mob.handleLavaMovement();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.ai.mob.getRNG()
                .nextFloat() < 0.8F) {
                this.ai.jump();
            }
        }
    }

    /** 26.3's TargetGoal: keeps a target in follow range, and in sight unless lost for long enough. */
    public abstract static class TargetGoal extends Goal {

        protected final MobAi ai;
        protected final boolean mustSee;
        private int unseenTicks;
        protected EntityLivingBase targetMob;
        protected int unseenMemoryTicks = 60;

        protected TargetGoal(MobAi ai, boolean mustSee) {
            this.ai = ai;
            this.mustSee = mustSee;
        }

        @Override
        public boolean canContinueToUse() {
            EntityLivingBase target = this.ai.getTarget();
            if (target == null) {
                target = this.targetMob;
            }
            if (target == null || !canAttack(target) || this.ai.mob.isOnSameTeam(target)) {
                return false;
            }
            double within = this.ai.followRange();
            if (this.ai.mob.getDistanceSqToEntity(target) > within * within) {
                return false;
            }
            if (this.mustSee) {
                if (this.ai.mob.getEntitySenses()
                    .canSee(target)) {
                    this.unseenTicks = 0;
                } else if (++this.unseenTicks > reducedTickDelay(this.unseenMemoryTicks)) {
                    return false;
                }
            }
            this.ai.setTarget(target);
            return true;
        }

        @Override
        public void start() {
            this.unseenTicks = 0;
        }

        @Override
        public void stop() {
            this.ai.setTarget(null);
            this.targetMob = null;
        }
    }

    /**
     * 26.3's HurtByTargetGoal: targets what hurt it last (universal anger, which 26.3 has off and 1.7.10 lacks, is
     * left out), and with alertOthers the others of its kind near (follow range about, 10 up and down) without one.
     */
    public static class HurtByTarget extends TargetGoal {

        private boolean alertSameType;
        private int timestamp;

        public HurtByTarget(MobAi ai) {
            super(ai, true);
            setFlags(TARGET);
        }

        public HurtByTarget setAlertOthers() {
            this.alertSameType = true;
            return this;
        }

        @Override
        public boolean canUse() {
            int ts = this.ai.mob.func_142015_aE();
            EntityLivingBase lastHurtByMob = this.ai.mob.getAITarget();
            if (ts != this.timestamp && lastHurtByMob != null) {
                return test(this.ai, lastHurtByMob, true, 0.0D, false, false, null)
                    && this.ai.mob.isWithinHomeDistance(
                        net.minecraft.util.MathHelper.floor_double(lastHurtByMob.posX),
                        net.minecraft.util.MathHelper.floor_double(lastHurtByMob.posY),
                        net.minecraft.util.MathHelper.floor_double(lastHurtByMob.posZ));
            }
            return false;
        }

        @Override
        public void start() {
            this.ai.setTarget(this.ai.mob.getAITarget());
            this.targetMob = this.ai.getTarget();
            this.timestamp = this.ai.mob.func_142015_aE();
            this.unseenMemoryTicks = 300;
            if (this.alertSameType) {
                alertOthers();
            }
            super.start();
        }

        protected void alertOthers() {
            EntityCreature mob = this.ai.mob;
            double within = this.ai.followRange();
            AxisAlignedBB box = AxisAlignedBB
                .getBoundingBox(mob.posX, mob.posY, mob.posZ, mob.posX + 1.0D, mob.posY + 1.0D, mob.posZ + 1.0D)
                .expand(within, 10.0D, within);
            for (Object o : mob.worldObj.getEntitiesWithinAABB(mob.getClass(), box)) {
                EntityCreature other = (EntityCreature) o;
                if (mob != other && ((AiMob) other).ai()
                    .getTarget() == null && !other.isOnSameTeam(mob.getAITarget())) {
                    alertOther(other, mob.getAITarget());
                }
            }
        }

        protected void alertOther(EntityCreature other, EntityLivingBase hurtByMob) {
            ((AiMob) other).ai()
                .setTarget(hurtByMob);
        }
    }

    /** 26.3's NearestAttackableTargetGoal for players: one time in (interval / 2), the nearest it may attack. */
    public static class NearestAttackablePlayer extends TargetGoal {

        protected final int randomInterval;
        protected EntityLivingBase target;
        private final boolean testInvisible = true;
        private final Predicate<EntityLivingBase> selector;

        public NearestAttackablePlayer(MobAi ai, int randomInterval, boolean mustSee,
            Predicate<EntityLivingBase> selector) {
            super(ai, mustSee);
            this.randomInterval = reducedTickDelay(randomInterval);
            this.selector = selector;
            setFlags(TARGET);
        }

        @Override
        public boolean canUse() {
            if (this.randomInterval > 0 && this.ai.mob.getRNG()
                .nextInt(this.randomInterval) != 0) {
                return false;
            }
            this.target = nearestPlayer(
                this.ai,
                true,
                this.ai.followRange(),
                this.mustSee,
                this.testInvisible,
                this.selector);
            return this.target != null;
        }

        @Override
        public void start() {
            this.ai.setTarget(this.target);
            super.start();
        }
    }

    /** How deep in water the mob is (26.3's fluid height): the highest water surface over its feet, 0 if none. */
    public static double waterHeight(Entity mob) {
        AxisAlignedBB bb = mob.boundingBox.contract(0.001D, 0.001D, 0.001D);
        int x0 = net.minecraft.util.MathHelper.floor_double(bb.minX);
        int x1 = net.minecraft.util.MathHelper.ceiling_double_int(bb.maxX);
        int y0 = net.minecraft.util.MathHelper.floor_double(bb.minY);
        int y1 = net.minecraft.util.MathHelper.ceiling_double_int(bb.maxY);
        int z0 = net.minecraft.util.MathHelper.floor_double(bb.minZ);
        int z1 = net.minecraft.util.MathHelper.ceiling_double_int(bb.maxZ);
        double height = 0.0D;
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    net.minecraft.block.Block b = mob.worldObj.getBlock(x, y, z);
                    if (b.getMaterial() == net.minecraft.block.material.Material.water) {
                        double surface = y + 1 - net.minecraft.block.BlockLiquid
                            .getLiquidHeightPercent(mob.worldObj.getBlockMetadata(x, y, z));
                        if (surface >= bb.minY) {
                            height = Math.max(surface - bb.minY, height);
                        }
                    }
                }
            }
        }
        return height;
    }

    /** An entity is one of the given ones. */
    public static boolean isOneOf(Entity e, Class<?>... classes) {
        for (Class<?> c : classes) {
            if (c.isInstance(e)) {
                return true;
            }
        }
        return false;
    }
}
