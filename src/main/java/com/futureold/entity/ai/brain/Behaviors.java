package com.futureold.entity.ai.brain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.futureold.block.ModBlocks;
import com.futureold.entity.ManhattanBox;
import com.futureold.entity.ai.AiMob;
import com.futureold.entity.ai.Goals;
import com.futureold.entity.ai.MobAi;
import com.futureold.entity.ai.Path;
import com.futureold.entity.ai.PathNavigation;
import com.futureold.entity.ai.RandomPos;
import com.futureold.entity.ai.WalkNodeEvaluator;

/**
 * 26.3's behaviors of brains (net.minecraft.world.entity.ai.behavior) the mod's mobs use, with BehaviorUtils: each is
 * 26.3's, its memories, durations and numbers as there.
 */
public final class Behaviors {

    private Behaviors() {}

    /** Plane.HORIZONTAL: north, east, south, west. */
    static final int[][] HORIZONTAL = { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 } };

    static MobAi ai(EntityCreature body) {
        return ((AiMob) body).ai();
    }

    /** Memories and their statuses in turn (ImmutableMap.of). */
    public static Map<Memory<?>, Memory.Status> mem(Object... memoriesAndStatuses) {
        Map<Memory<?>, Memory.Status> m = new LinkedHashMap<>();
        for (int i = 0; i < memoriesAndStatuses.length; i += 2) {
            m.put((Memory<?>) memoriesAndStatuses[i], (Memory.Status) memoriesAndStatuses[i + 1]);
        }
        return m;
    }

    static final Memory.Status PRESENT = Memory.Status.VALUE_PRESENT;
    static final Memory.Status ABSENT = Memory.Status.VALUE_ABSENT;
    static final Memory.Status REGISTERED = Memory.Status.REGISTERED;

    /** Entity.blockPosition. */
    static int[] blockPos(EntityCreature e) {
        return new int[] { MathHelper.floor_double(e.posX), MathHelper.floor_double(e.posY),
            MathHelper.floor_double(e.posZ) };
    }

    /** UniformInt.sample: between both, inclusive. */
    public static int sample(Random random, int minInclusive, int maxInclusive) {
        return random.nextInt(maxInclusive - minInclusive + 1) + minInclusive;
    }

    /** No collision at a place (BlockState.getCollisionShape().isEmpty()). */
    static boolean noCollision(World world, int x, int y, int z) {
        return Double.isNaN(WalkNodeEvaluator.collisionTop(world, x, y, z));
    }

    /** A fluid there (FluidState.isEmpty() not): water (waterlogged too) or lava. */
    static boolean hasFluid(World world, int x, int y, int z) {
        return RandomPos.isWater(world, x, y, z) || world.getBlock(x, y, z)
            .getMaterial() == net.minecraft.block.material.Material.lava;
    }

    // ------------------------------------------------------------------ BehaviorUtils

    public static void lookAtEntity(EntityCreature looker, EntityLivingBase target) {
        Brain.of(looker)
            .setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(target, true));
    }

    public static void setWalkAndLookTargetMemories(EntityCreature walker, PositionTracker target, float speedModifier,
        int closeEnoughDistance) {
        Brain<?> brain = Brain.of(walker);
        brain.setMemory(Memory.LOOK_TARGET, target);
        brain.setMemory(Memory.WALK_TARGET, new WalkTarget(target, speedModifier, closeEnoughDistance));
    }

    public static void lockGazeAndWalkToEachOther(EntityCreature a, EntityCreature b, float speedModifier,
        int closeEnoughDistance) {
        lookAtEntity(a, b);
        lookAtEntity(b, a);
        setWalkAndLookTargetMemories(a, new PositionTracker.EntityTracker(b, true), speedModifier, closeEnoughDistance);
        setWalkAndLookTargetMemories(b, new PositionTracker.EntityTracker(a, true), speedModifier, closeEnoughDistance);
    }

    public static boolean entityIsVisible(Brain<?> brain, EntityLivingBase target) {
        Optional<NearestVisibleLivingEntities> visible = brain.getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
        return visible.isPresent() && visible.get()
            .contains(target);
    }

    public static boolean isBreeding(EntityCreature body) {
        return Brain.of(body)
            .hasMemoryValue(Memory.BREED_TARGET);
    }

    // ------------------------------------------------------------------ core

    /**
     * AnimalPanic: hurt by what panics it (or still panicking), it remembers it panics (100 to 120 ticks) and runs, at
     * the speed, each time its path is done to a random place on land within 5 (4 up and down), to water within 5 if
     * it burns.
     */
    public static class AnimalPanic<E extends EntityCreature> extends Behavior<E> {

        private final float speedModifier;
        /** AnimalPanic(speed, flyHeight): a flyer's place, in the air or water by its look; else on land. */
        private final Integer flyHeight;

        public AnimalPanic(float speedModifier) {
            this(speedModifier, null);
        }

        public AnimalPanic(float speedModifier, int flyHeight) {
            this(speedModifier, Integer.valueOf(flyHeight));
        }

        private AnimalPanic(float speedModifier, Integer flyHeight) {
            super(mem(Memory.IS_PANICKING, REGISTERED, Memory.HURT_BY, REGISTERED), 100, 120);
            this.speedModifier = speedModifier;
            this.flyHeight = flyHeight;
        }

        @Override
        protected boolean checkExtraStartConditions(World level, E body) {
            Brain<?> brain = Brain.of(body);
            Optional<DamageSource> hurtBy = brain.getMemory(Memory.HURT_BY);
            return hurtBy.isPresent() && Goals.isPanicCause(hurtBy.get()) || brain.hasMemoryValue(Memory.IS_PANICKING);
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            return true;
        }

        @Override
        protected void start(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            brain.setMemory(Memory.IS_PANICKING, Boolean.TRUE);
            brain.eraseMemory(Memory.WALK_TARGET);
            ai(body).navigation.stop();
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            Brain.of(body)
                .eraseMemory(Memory.IS_PANICKING);
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            if (ai(body).navigation.isDone()) {
                Vec3 panicToPos = getPanicPos(body, level);
                if (panicToPos != null) {
                    Brain.of(body)
                        .setMemory(Memory.WALK_TARGET, new WalkTarget(panicToPos, this.speedModifier, 0));
                }
            }
        }

        private Vec3 getPanicPos(E body, World level) {
            if (body.isBurning()) {
                int[] water = lookForWater(level, body);
                if (water != null) {
                    return Vec3.createVectorHelper(water[0] + 0.5D, water[1], water[2] + 0.5D);
                }
            }
            if (this.flyHeight != null) {
                double[] view = viewVector(body);
                return RandomPos.airAndWater((AiMob) body, 5, 4, this.flyHeight, view[0], view[2], Math.PI / 2.0D);
            }
            return RandomPos.landPos((AiMob) body, 5, 4);
        }

        /**
         * The nearest water by manhattan distance in the box of 5 (1 up and down), if its own place has no collision.
         */
        private static int[] lookForWater(World level, EntityCreature mob) {
            int[] p = blockPos(mob);
            if (!noCollision(level, p[0], p[1], p[2])) {
                return null;
            }
            for (int[] d : ManhattanBox.offsets(5, 1, 5)) {
                if (RandomPos.isWater(level, p[0] + d[0], p[1] + d[1], p[2] + d[2])) {
                    return new int[] { p[0] + d[0], p[1] + d[1], p[2] + d[2] };
                }
            }
            return null;
        }
    }

    /** LookAtTargetSink: it looks at what it remembers to look at while it sees that (min to max ticks). */
    public static class LookAtTargetSink<E extends EntityCreature> extends Behavior<E> {

        public LookAtTargetSink(int minDuration, int maxDuration) {
            super(mem(Memory.LOOK_TARGET, PRESENT), minDuration, maxDuration);
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            Optional<PositionTracker> t = Brain.of(body)
                .getMemory(Memory.LOOK_TARGET);
            return t.isPresent() && t.get()
                .isVisibleBy(body);
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            Brain.of(body)
                .eraseMemory(Memory.LOOK_TARGET);
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            Optional<PositionTracker> t = Brain.of(body)
                .getMemory(Memory.LOOK_TARGET);
            if (t.isPresent()) {
                Vec3 pos = t.get()
                    .currentPosition();
                ai(body).lookControl.setLookAt(pos.xCoord, pos.yCoord, pos.zCoord);
            }
        }
    }

    /**
     * MoveToTargetSink: a path to its walk target (150 to 250 ticks), found again when the target moves over 2 blocks;
     * a target it can't reach is noted (cant_reach_walk_target_since), and a partial step toward it tried; stuck, it
     * waits up to 40 ticks.
     */
    public static class MoveToTargetSink<E extends EntityCreature> extends Behavior<E> {

        private int remainingCooldown;
        private Path path;
        private int[] lastTargetPos;
        private float speedModifier;

        public MoveToTargetSink() {
            this(150, 250);
        }

        public MoveToTargetSink(int minTimeout, int maxTimeout) {
            super(
                mem(Memory.CANT_REACH_WALK_TARGET_SINCE, REGISTERED, Memory.PATH, ABSENT, Memory.WALK_TARGET, PRESENT),
                minTimeout,
                maxTimeout);
        }

        @Override
        protected boolean checkExtraStartConditions(World level, E body) {
            if (this.remainingCooldown > 0) {
                this.remainingCooldown--;
                return false;
            }
            Brain<?> brain = Brain.of(body);
            WalkTarget walkTarget = brain.getMemory(Memory.WALK_TARGET)
                .get();
            boolean reachedTarget = reachedTarget(body, walkTarget);
            if (!reachedTarget && tryComputePath(body, walkTarget, level.getTotalWorldTime())) {
                this.lastTargetPos = walkTarget.getTarget()
                    .currentBlockPosition();
                return true;
            }
            brain.eraseMemory(Memory.WALK_TARGET);
            if (reachedTarget) {
                brain.eraseMemory(Memory.CANT_REACH_WALK_TARGET_SINCE);
            }
            return false;
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            if (this.path == null || this.lastTargetPos == null) {
                return false;
            }
            Optional<WalkTarget> walkTarget = Brain.of(body)
                .getMemory(Memory.WALK_TARGET);
            return !ai(body).navigation.isDone() && walkTarget.isPresent() && !reachedTarget(body, walkTarget.get());
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            Optional<WalkTarget> walkTarget = brain.getMemory(Memory.WALK_TARGET);
            if (walkTarget.isPresent() && !reachedTarget(body, walkTarget.get()) && ai(body).navigation.isStuck()) {
                this.remainingCooldown = level.rand.nextInt(40);
            }
            ai(body).navigation.stop();
            brain.eraseMemory(Memory.WALK_TARGET);
            brain.eraseMemory(Memory.PATH);
            this.path = null;
        }

        @Override
        protected void start(World level, E body, long timestamp) {
            Brain.of(body)
                .setMemory(Memory.PATH, this.path);
            ai(body).navigation.moveTo(this.path, this.speedModifier);
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            Path newPath = ai(body).navigation.getPath();
            Brain<?> brain = Brain.of(body);
            if (this.path != newPath) {
                this.path = newPath;
                brain.setMemory(Memory.PATH, newPath);
            }
            if (newPath != null && this.lastTargetPos != null) {
                WalkTarget walkTarget = brain.getMemory(Memory.WALK_TARGET)
                    .get();
                int[] t = walkTarget.getTarget()
                    .currentBlockPosition();
                if (distSqr(t, this.lastTargetPos) > 4.0D
                    && tryComputePath(body, walkTarget, level.getTotalWorldTime())) {
                    this.lastTargetPos = t;
                    start(level, body, timestamp);
                }
            }
        }

        private static double distSqr(int[] a, int[] b) {
            double dx = a[0] - b[0];
            double dy = a[1] - b[1];
            double dz = a[2] - b[2];
            return dx * dx + dy * dy + dz * dz;
        }

        private boolean tryComputePath(E body, WalkTarget walkTarget, long timestamp) {
            int[] targetPos = walkTarget.getTarget()
                .currentBlockPosition();
            PathNavigation nav = ai(body).navigation;
            this.path = nav.createPath(targetPos[0], targetPos[1], targetPos[2], 0);
            this.speedModifier = walkTarget.getSpeedModifier();
            Brain<?> brain = Brain.of(body);
            if (reachedTarget(body, walkTarget)) {
                brain.eraseMemory(Memory.CANT_REACH_WALK_TARGET_SINCE);
            } else {
                boolean canReach = this.path != null && this.path.canReach();
                if (canReach) {
                    brain.eraseMemory(Memory.CANT_REACH_WALK_TARGET_SINCE);
                } else if (!brain.hasMemoryValue(Memory.CANT_REACH_WALK_TARGET_SINCE)) {
                    brain.setMemory(Memory.CANT_REACH_WALK_TARGET_SINCE, timestamp);
                }
                if (this.path != null) {
                    return true;
                }
                Vec3 partialStep = RandomPos.defaultPosTowards(
                    (AiMob) body,
                    10,
                    7,
                    Vec3.createVectorHelper(targetPos[0] + 0.5D, targetPos[1], targetPos[2] + 0.5D),
                    (float) (Math.PI / 2));
                if (partialStep != null) {
                    this.path = nav.createPath(partialStep.xCoord, partialStep.yCoord, partialStep.zCoord, 0);
                    return this.path != null;
                }
            }
            return false;
        }

        private boolean reachedTarget(E body, WalkTarget walkTarget) {
            int[] t = walkTarget.getTarget()
                .currentBlockPosition();
            int[] p = blockPos(body);
            return Math.abs(t[0] - p[0]) + Math.abs(t[1] - p[1]) + Math.abs(t[2] - p[2])
                <= walkTarget.getCloseEnoughDist();
        }
    }

    /** CountDownCooldownTicks: the memory counts down by a tick each tick, and goes at 0. */
    public static class CountDownCooldownTicks<E extends EntityCreature> extends Behavior<E> {

        private final Memory<Integer> cooldownTicks;

        public CountDownCooldownTicks(Memory<Integer> cooldownTicks) {
            super(mem(cooldownTicks, PRESENT));
            this.cooldownTicks = cooldownTicks;
        }

        @Override
        protected boolean timedOut(long timestamp) {
            return false;
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            Optional<Integer> ticks = Brain.of(body)
                .getMemory(this.cooldownTicks);
            return ticks.isPresent() && ticks.get() > 0;
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            brain.setMemory(
                this.cooldownTicks,
                brain.getMemory(this.cooldownTicks)
                    .get() - 1);
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            Brain.of(body)
                .eraseMemory(this.cooldownTicks);
        }
    }

    // ------------------------------------------------------------------ idle

    /**
     * SetEntityLookTargetSometimes: every so often (the interval's ticks) it looks at the nearest visible one of the
     * kind within the distance.
     */
    public static <E extends EntityCreature> OneShot<E> setEntityLookTargetSometimes(Predicate<EntityLivingBase> kind,
        float maxDist, int minInterval, int maxInterval) {
        float maxDistSqr = maxDist * maxDist;
        int[] ticksUntilNextStart = { 0 };
        return OneShot.create(
            mem(Memory.LOOK_TARGET, ABSENT, Memory.NEAREST_VISIBLE_LIVING_ENTITIES, PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                Optional<EntityLivingBase> target = brain.getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES)
                    .get()
                    .findClosest(kind.and(mob -> mob.getDistanceSqToEntity(body) <= maxDistSqr));
                if (!target.isPresent()) {
                    return false;
                }
                // SetEntityLookTargetSometimes.Ticker
                if (ticksUntilNextStart[0] == 0) {
                    ticksUntilNextStart[0] = sample(level.rand, minInterval, maxInterval) - 1;
                    return false;
                }
                if (--ticksUntilNextStart[0] != 0) {
                    return false;
                }
                brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(target.get(), true));
                return true;
            });
    }

    /**
     * RandomLookAround: with nothing to look at and its gaze not cooling down, it looks a random way within the yaw of
     * its turn, at a pitch between both, then not again for a time of the interval's (min to max ticks).
     */
    public static class RandomLookAround<E extends EntityCreature> extends Behavior<E> {

        private final int minInterval;
        private final int maxInterval;
        private final float maxYaw;
        private final float minPitch;
        private final float pitchRange;

        public RandomLookAround(int minInterval, int maxInterval, float maxYaw, float minPitch, float maxPitch) {
            super(mem(Memory.LOOK_TARGET, ABSENT, Memory.GAZE_COOLDOWN_TICKS, ABSENT));
            if (minPitch > maxPitch) {
                throw new IllegalArgumentException(
                    "Minimum pitch is larger than maximum pitch! " + minPitch + " > " + maxPitch);
            }
            this.minInterval = minInterval;
            this.maxInterval = maxInterval;
            this.maxYaw = maxYaw;
            this.minPitch = minPitch;
            this.pitchRange = maxPitch - minPitch;
        }

        @Override
        protected void start(World level, E body, long timestamp) {
            Random random = body.getRNG();
            float pitch = MathHelper.clamp_float(random.nextFloat() * this.pitchRange + this.minPitch, -90.0F, 90.0F);
            float rotation = MathHelper
                .wrapAngleTo180_float(body.rotationYaw + 2.0F * random.nextFloat() * this.maxYaw - this.maxYaw);
            // Vec3.directionFromRotation
            float x = pitch * (float) (Math.PI / 180.0D);
            float y = -rotation * (float) (Math.PI / 180.0D);
            float yc = MathHelper.cos(y);
            float ys = MathHelper.sin(y);
            float xc = MathHelper.cos(x);
            float xs = MathHelper.sin(x);
            Brain<?> brain = Brain.of(body);
            brain.setMemory(
                Memory.LOOK_TARGET,
                new PositionTracker.BlockPosTracker(
                    Vec3.createVectorHelper(
                        body.posX + ys * xc,
                        body.posY + body.getEyeHeight() - xs,
                        body.posZ + yc * xc)));
            brain.setMemory(Memory.GAZE_COOLDOWN_TICKS, sample(random, this.minInterval, this.maxInterval));
        }
    }

    /** Players (EntityTypes.PLAYER). */
    public static final Predicate<EntityLivingBase> PLAYER = e -> e instanceof EntityPlayer;

    /**
     * AnimalMakeLove: in love, it and the nearest visible one of its kind that may mate with it (and does not panic)
     * walk to each other; within 3 after 60 to 110 ticks it breeds (the mob's spawnChildFromBreeding).
     */
    public static class AnimalMakeLove<E extends EntityCreature> extends Behavior<E> {

        private static final int BREED_RANGE = 3;
        private final Class<? extends EntityAnimal> partnerType;
        private final float speedModifier;
        private final int closeEnoughDistance;
        private long spawnChildAtTime;

        public AnimalMakeLove(Class<? extends EntityAnimal> partnerType) {
            this(partnerType, 1.0F, 2);
        }

        public AnimalMakeLove(Class<? extends EntityAnimal> partnerType, float speedModifier, int closeEnoughDistance) {
            super(
                mem(
                    Memory.NEAREST_VISIBLE_LIVING_ENTITIES,
                    PRESENT,
                    Memory.BREED_TARGET,
                    ABSENT,
                    Memory.WALK_TARGET,
                    REGISTERED,
                    Memory.LOOK_TARGET,
                    REGISTERED,
                    Memory.IS_PANICKING,
                    ABSENT),
                110);
            this.partnerType = partnerType;
            this.speedModifier = speedModifier;
            this.closeEnoughDistance = closeEnoughDistance;
        }

        private static boolean panicking(EntityLivingBase e) {
            return e instanceof BrainMob && ((BrainMob) e).isPanicking();
        }

        @Override
        protected boolean checkExtraStartConditions(World level, E body) {
            return ((EntityAnimal) body).isInLove() && findValidBreedPartner(body) != null;
        }

        @Override
        protected void start(World level, E body, long timestamp) {
            EntityAnimal partner = findValidBreedPartner(body);
            Brain.of(body)
                .setMemory(Memory.BREED_TARGET, partner);
            Brain.of(partner)
                .setMemory(Memory.BREED_TARGET, (EntityAnimal) body);
            lockGazeAndWalkToEachOther(body, partner, this.speedModifier, this.closeEnoughDistance);
            int duration = 60 + body.getRNG()
                .nextInt(50);
            this.spawnChildAtTime = timestamp + duration;
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            if (!hasBreedTargetOfRightType(body)) {
                return false;
            }
            EntityAnimal partner = getBreedTarget(body);
            return partner.isEntityAlive() && ((EntityAnimal) body).canMateWith(partner)
                && entityIsVisible(Brain.of(body), partner)
                && timestamp <= this.spawnChildAtTime
                && !panicking(body)
                && !panicking(partner);
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            EntityAnimal partner = getBreedTarget(body);
            lockGazeAndWalkToEachOther(body, partner, this.speedModifier, this.closeEnoughDistance);
            if (body.getDistanceSqToEntity(partner) < BREED_RANGE * BREED_RANGE && timestamp >= this.spawnChildAtTime) {
                ((BrainMob) body).spawnChildFromBreeding(partner);
                Brain.of(body)
                    .eraseMemory(Memory.BREED_TARGET);
                Brain.of(partner)
                    .eraseMemory(Memory.BREED_TARGET);
            }
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            brain.eraseMemory(Memory.BREED_TARGET);
            brain.eraseMemory(Memory.WALK_TARGET);
            brain.eraseMemory(Memory.LOOK_TARGET);
            this.spawnChildAtTime = 0L;
        }

        private EntityAnimal getBreedTarget(E body) {
            return (EntityAnimal) Brain.of(body)
                .getMemory(Memory.BREED_TARGET)
                .get();
        }

        private boolean hasBreedTargetOfRightType(E body) {
            Optional<net.minecraft.entity.EntityAgeable> t = Brain.of(body)
                .getMemory(Memory.BREED_TARGET);
            return t.isPresent() && this.partnerType.isInstance(t.get()) && t.get() instanceof BrainMob;
        }

        private EntityAnimal findValidBreedPartner(E body) {
            Optional<EntityLivingBase> p = Brain.of(body)
                .getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES)
                .get()
                .findClosest(
                    e -> this.partnerType.isInstance(e) && e instanceof BrainMob
                        && ((EntityAnimal) body).canMateWith((EntityAnimal) e)
                        && !panicking(e));
            return (EntityAnimal) p.orElse(null);
        }
    }

    /**
     * FollowTemptation: it follows the player tempting it (looking at it) to within 2.5, and once that ends waits 100
     * ticks before it may be tempted again.
     */
    public static class FollowTemptation<E extends EntityCreature> extends Behavior<E> {

        public static final int TEMPTATION_COOLDOWN = 100;
        private final Function<EntityCreature, Float> speedModifier;
        private final Function<EntityCreature, Double> closeEnough;
        /** It walks to the player's eyes (the ghastling's), not its feet. */
        private final boolean lookInTheEyes;

        public FollowTemptation(float speedModifier) {
            this(speedModifier, 2.5D);
        }

        public FollowTemptation(float speedModifier, double closeEnough) {
            this(speedModifier, mob -> closeEnough);
        }

        /** closeEnoughDistance by the mob (a baby nautilus 2.5, a grown one 3.5). */
        public FollowTemptation(float speedModifier, Function<EntityCreature, Double> closeEnough) {
            this(speedModifier, closeEnough, false);
        }

        public FollowTemptation(float speedModifier, Function<EntityCreature, Double> closeEnough,
            boolean lookInTheEyes) {
            this(mob -> speedModifier, closeEnough, lookInTheEyes);
        }

        /** FollowTemptation(speedModifier): the speed by the mob (the axolotl's: in water or not). */
        public FollowTemptation(Function<EntityCreature, Float> speedModifier) {
            this(speedModifier, mob -> 2.5D, false);
        }

        public FollowTemptation(Function<EntityCreature, Float> speedModifier,
            Function<EntityCreature, Double> closeEnough, boolean lookInTheEyes) {
            super(
                mem(
                    Memory.LOOK_TARGET,
                    REGISTERED,
                    Memory.WALK_TARGET,
                    REGISTERED,
                    Memory.TEMPTATION_COOLDOWN_TICKS,
                    ABSENT,
                    Memory.TEMPTING_PLAYER,
                    PRESENT,
                    Memory.BREED_TARGET,
                    ABSENT,
                    Memory.IS_PANICKING,
                    ABSENT));
            this.speedModifier = speedModifier;
            this.closeEnough = closeEnough;
            this.lookInTheEyes = lookInTheEyes;
        }

        @Override
        protected boolean timedOut(long timestamp) {
            return false;
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            return brain.hasMemoryValue(Memory.TEMPTING_PLAYER) && !brain.hasMemoryValue(Memory.BREED_TARGET)
                && !brain.hasMemoryValue(Memory.IS_PANICKING);
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            brain.setMemory(Memory.TEMPTATION_COOLDOWN_TICKS, TEMPTATION_COOLDOWN);
            brain.eraseMemory(Memory.WALK_TARGET);
            brain.eraseMemory(Memory.LOOK_TARGET);
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            Brain<?> brain = Brain.of(body);
            EntityPlayer player = brain.getMemory(Memory.TEMPTING_PLAYER)
                .get();
            brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(player, true));
            double close = this.closeEnough.apply(body);
            if (body.getDistanceSqToEntity(player) < close * close) {
                brain.eraseMemory(Memory.WALK_TARGET);
            } else {
                brain.setMemory(
                    Memory.WALK_TARGET,
                    new WalkTarget(
                        new PositionTracker.EntityTracker(player, this.lookInTheEyes, this.lookInTheEyes),
                        this.speedModifier.apply(body),
                        2));
            }
        }
    }

    /**
     * StartAttacking: when it may, it remembers the target it finds as its attack target (one it can attack), its
     * not reaching its walk target forgotten.
     */
    public static <E extends EntityCreature> OneShot<E> startAttacking(Predicate<E> canAttack,
        Function<E, Optional<EntityLivingBase>> targetFinder) {
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, ABSENT, Memory.CANT_REACH_WALK_TARGET_SINCE, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                if (!canAttack.test(body)) {
                    return false;
                }
                Optional<EntityLivingBase> target = targetFinder.apply(body);
                if (!target.isPresent() || !Goals.canAttack(target.get())) {
                    return false;
                }
                Brain<?> brain = Brain.of(body);
                brain.setMemory(Memory.ATTACK_TARGET, target.get());
                brain.eraseMemory(Memory.CANT_REACH_WALK_TARGET_SINCE);
                return true;
            });
    }

    /**
     * StopAttackingIfTargetInvalid: the attack target is forgotten once it can't be attacked, is dead or elsewhere, or
     * it has not been reached for 200 ticks.
     */
    public static <E extends EntityCreature> OneShot<E> stopAttackingIfTargetInvalid() {
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, PRESENT, Memory.CANT_REACH_WALK_TARGET_SINCE, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                EntityLivingBase target = brain.getMemory(Memory.ATTACK_TARGET)
                    .get();
                Optional<Long> cantReachSince = brain.getMemory(Memory.CANT_REACH_WALK_TARGET_SINCE);
                boolean tired = cantReachSince.isPresent()
                    && body.worldObj.getTotalWorldTime() - cantReachSince.get() > 200L;
                if (!(Goals.canAttack(target) && !tired
                    && target.isEntityAlive()
                    && target.worldObj == body.worldObj)) {
                    brain.eraseMemory(Memory.ATTACK_TARGET);
                }
                return true;
            });
    }

    /**
     * TryFindLand: in water, without a target, every 60 ticks it goes to the nearest place out of the fluid within
     * the range (not straight up or down) with nothing in it and a sturdy top under it.
     */
    public static <E extends EntityCreature> OneShot<E> tryFindLand(int range, float speedModifier) {
        long[] nextOkStartTime = { 0L };
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, ABSENT, Memory.WALK_TARGET, ABSENT, Memory.LOOK_TARGET, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                int[] p = blockPos(body);
                if (!RandomPos.isWater(level, p[0], p[1], p[2])) {
                    return false;
                }
                if (timestamp < nextOkStartTime[0]) {
                    nextOkStartTime[0] = timestamp + 60L;
                    return true;
                }
                for (int[] d : ManhattanBox.offsets(range)) {
                    int x = p[0] + d[0];
                    int y = p[1] + d[1];
                    int z = p[2] + d[2];
                    if ((d[0] != 0 || d[2] != 0) && !hasFluid(level, x, y, z)
                        && noCollision(level, x, y, z)
                        && level.isSideSolid(x, y - 1, z, ForgeDirection.UP)) {
                        PositionTracker.BlockPosTracker t = new PositionTracker.BlockPosTracker(x, y, z);
                        Brain<?> brain = Brain.of(body);
                        brain.setMemory(Memory.LOOK_TARGET, t);
                        brain.setMemory(Memory.WALK_TARGET, new WalkTarget(t, speedModifier, 1));
                        break;
                    }
                }
                nextOkStartTime[0] = timestamp + 60L;
                return true;
            });
    }

    /**
     * TryFindLandNearLiquid: out of water, without a target, every 40 ticks it goes to the nearest place within the
     * range (not straight up or down) with nothing in it, something under it, and air beside it over water.
     */
    public static <E extends EntityCreature> OneShot<E> tryFindLandNearWater(int range, float speedModifier) {
        long[] nextOkStartTime = { 0L };
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, ABSENT, Memory.WALK_TARGET, ABSENT, Memory.LOOK_TARGET, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                int[] p = blockPos(body);
                if (RandomPos.isWater(level, p[0], p[1], p[2])) {
                    return false;
                }
                if (timestamp < nextOkStartTime[0]) {
                    nextOkStartTime[0] = timestamp + 40L;
                    return true;
                }
                search: for (int[] d : ManhattanBox.offsets(range)) {
                    int x = p[0] + d[0];
                    int y = p[1] + d[1];
                    int z = p[2] + d[2];
                    if (d[0] == 0 && d[2] == 0 || !noCollision(level, x, y, z) || noCollision(level, x, y - 1, z)) {
                        continue;
                    }
                    for (int[] dir : HORIZONTAL) {
                        if (level.isAirBlock(x + dir[0], y, z + dir[1])
                            && RandomPos.isWater(level, x + dir[0], y - 1, z + dir[1])) {
                            PositionTracker.BlockPosTracker t = new PositionTracker.BlockPosTracker(x, y, z);
                            Brain<?> brain = Brain.of(body);
                            brain.setMemory(Memory.LOOK_TARGET, t);
                            brain.setMemory(Memory.WALK_TARGET, new WalkTarget(t, speedModifier, 0));
                            break search;
                        }
                    }
                }
                nextOkStartTime[0] = timestamp + 40L;
                return true;
            });
    }

    /**
     * TryLaySpawnOnFluidNearLand: pregnant, on the ground and out of water, it lays the block on the first water
     * beside the block under it (north, east, south, west) whose top is open and has air over it.
     */
    public static <E extends EntityCreature> OneShot<E> tryLaySpawnOnWaterNearLand(Block spawnBlock, String sound) {
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, ABSENT, Memory.WALK_TARGET, PRESENT, Memory.IS_PREGNANT, PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                if (body.isInWater() || !body.onGround) {
                    return false;
                }
                int[] p = blockPos(body);
                int by = p[1] - 1;
                for (int[] dir : HORIZONTAL) {
                    int x = p[0] + dir[0];
                    int z = p[2] + dir[1];
                    double top = WalkNodeEvaluator.collisionTop(level, x, by, z);
                    boolean openTop = Double.isNaN(top) || top < by + 1;
                    if (openTop && RandomPos.isWater(level, x, by, z) && level.isAirBlock(x, by + 1, z)) {
                        level.setBlock(x, by + 1, z, spawnBlock, 0, 3);
                        com.futureold.block.Vibrations.emit(level, x + 0.5D, by + 1.5D, z + 0.5D, 13, body);
                        level.playSoundAtEntity(body, sound, 1.0F, 1.0F);
                        Brain.of(body)
                            .eraseMemory(Memory.IS_PREGNANT);
                        return true;
                    }
                }
                return true;
            });
    }

    // ------------------------------------------------------------------ strolling

    /** RandomStroll.stroll: to a random place on land within 10 (7 up and down); from water too if it may. */
    public static <E extends EntityCreature> OneShot<E> stroll(float speedModifier, boolean mayStrollFromWater) {
        return strollOrSwim(
            speedModifier,
            body -> RandomPos.landPos((AiMob) body, 10, 7),
            mayStrollFromWater ? b -> true : b -> !b.isInWater());
    }

    /**
     * RandomStroll.fly: to a random place in the air or water within 10 (7 up and down, at least 2 under the ground's
     * top), within 90 degrees of its look.
     */
    public static <E extends EntityCreature> OneShot<E> strollFly(float speedModifier) {
        return strollOrSwim(speedModifier, body -> {
            double[] view = viewVector(body);
            return RandomPos.airAndWater((AiMob) body, 10, 7, -2, view[0], view[2], Math.PI / 2.0D);
        }, b -> true);
    }

    /** LivingEntity.getViewVector(0): by its last tick's head turn and pitch. */
    static double[] viewVector(EntityCreature body) {
        float x = body.prevRotationPitch * (float) (Math.PI / 180.0D);
        float y = -body.prevRotationYawHead * (float) (Math.PI / 180.0D);
        float yc = MathHelper.cos(y);
        float ys = MathHelper.sin(y);
        float xc = MathHelper.cos(x);
        float xs = MathHelper.sin(x);
        return new double[] { ys * xc, -xs, yc * xc };
    }

    /** RandomStroll.swim: in water, to a random place in water, as far as it finds (SWIM_XY_DISTANCE_TIERS). */
    public static <E extends EntityCreature> OneShot<E> swim(float speedModifier) {
        return strollOrSwim(speedModifier, Behaviors::getTargetSwimPos, EntityCreature::isInWater);
    }

    private static <E extends EntityCreature> OneShot<E> strollOrSwim(float speedModifier,
        Function<EntityCreature, Vec3> fetchTargetPos, Predicate<EntityCreature> canRun) {
        return OneShot.create(mem(Memory.WALK_TARGET, ABSENT), (OneShot.Trigger<E>) (level, body, timestamp) -> {
            if (!canRun.test(body)) {
                return false;
            }
            Vec3 pos = fetchTargetPos.apply(body);
            Brain.of(body)
                .setMemory(
                    Memory.WALK_TARGET,
                    Optional.ofNullable(pos == null ? null : new WalkTarget(pos, speedModifier, 0)));
            return true;
        });
    }

    private static final int[][] SWIM_XY_DISTANCE_TIERS = { { 1, 1 }, { 3, 3 }, { 5, 5 }, { 6, 5 }, { 7, 7 },
        { 10, 7 } };

    private static Vec3 getTargetSwimPos(EntityCreature body) {
        Vec3 fallback = null;
        Vec3 targetPos = null;
        for (int[] distance : SWIM_XY_DISTANCE_TIERS) {
            if (fallback == null) {
                targetPos = RandomPos.swimmablePos((AiMob) body, distance[0], distance[1]);
            } else {
                // position + (fallback - position).normalize() * (d0, d1, d0)
                double dx = fallback.xCoord - body.posX;
                double dy = fallback.yCoord - body.posY;
                double dz = fallback.zCoord - body.posZ;
                double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (len < 1.0E-4D) {
                    dx = dy = dz = 0.0D;
                } else {
                    dx /= len;
                    dy /= len;
                    dz /= len;
                }
                targetPos = Vec3.createVectorHelper(
                    body.posX + dx * distance[0],
                    body.posY + dy * distance[1],
                    body.posZ + dz * distance[0]);
            }
            boolean restrict = RandomPos.mobRestricted(body, distance[0]);
            if (targetPos == null) {
                return fallback;
            }
            int[] t = { MathHelper.floor_double(targetPos.xCoord), MathHelper.floor_double(targetPos.yCoord),
                MathHelper.floor_double(targetPos.zCoord) };
            if (!hasFluid(body.worldObj, t[0], t[1], t[2]) || RandomPos.isRestricted(restrict, body, t)) {
                return fallback;
            }
            fallback = targetPos;
        }
        return targetPos;
    }

    /** SetWalkTargetFromLookTarget: it walks to what it looks at. */
    public static <E extends EntityCreature> OneShot<E> setWalkTargetFromLookTarget(float speedModifier,
        int closeEnoughDistance) {
        return setWalkTargetFromLookTarget(mob -> true, mob -> speedModifier, closeEnoughDistance);
    }

    /** SetWalkTargetFromLookTarget.create(canSetWalkTargetPredicate, speedModifier, closeEnoughDistance). */
    public static <E extends EntityCreature> OneShot<E> setWalkTargetFromLookTarget(Predicate<E> canSetWalkTarget,
        Function<E, Float> speedModifier, int closeEnoughDistance) {
        return OneShot.create(
            mem(Memory.WALK_TARGET, ABSENT, Memory.LOOK_TARGET, PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                if (!canSetWalkTarget.test(body)) {
                    return false;
                }
                Brain<?> brain = Brain.of(body);
                brain.setMemory(
                    Memory.WALK_TARGET,
                    new WalkTarget(
                        brain.getMemory(Memory.LOOK_TARGET)
                            .get(),
                        speedModifier.apply(body),
                        closeEnoughDistance));
                return true;
            });
    }

    // ------------------------------------------------------------------ long jumps

    /** What a long jumper does that its behaviors set (Mob.setDiscardFriction, its pose, its jump boost). */
    public interface LongJumper {

        void setDiscardFriction(boolean discardFriction);

        /** Pose.LONG_JUMPING, or back to standing. */
        void setLongJumping(boolean longJumping);

        /** LivingEntity.getJumpBoostPower. */
        float getJumpBoostPower();
    }

    /**
     * LongJumpMidJump: in the air, mid jump, it keeps its speed (no friction); landed, it slows to a tenth sideways,
     * plays the landing sound and waits a random time before the next jump.
     */
    public static class LongJumpMidJump<E extends EntityCreature> extends Behavior<E> {

        private final int minCooldown;
        private final int maxCooldown;
        private final String landingSound;

        public LongJumpMidJump(int minCooldown, int maxCooldown, String landingSound) {
            super(mem(Memory.LOOK_TARGET, REGISTERED, Memory.LONG_JUMP_MID_JUMP, PRESENT), 100);
            this.minCooldown = minCooldown;
            this.maxCooldown = maxCooldown;
            this.landingSound = landingSound;
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            return !body.onGround;
        }

        @Override
        protected void start(World level, E body, long timestamp) {
            ((LongJumper) body).setDiscardFriction(true);
            ((LongJumper) body).setLongJumping(true);
        }

        @Override
        protected void stop(World level, E body, long timestamp) {
            if (body.onGround) {
                body.motionX *= 0.1F;
                body.motionZ *= 0.1F;
                level.playSoundAtEntity(body, this.landingSound, 2.0F, 1.0F);
            }
            ((LongJumper) body).setDiscardFriction(false);
            ((LongJumper) body).setLongJumping(false);
            Brain<?> brain = Brain.of(body);
            brain.eraseMemory(Memory.LONG_JUMP_MID_JUMP);
            brain.setMemory(Memory.LONG_JUMP_COOLDOWN_TICKS, sample(level.rand, this.minCooldown, this.maxCooldown));
        }
    }

    /**
     * LongJumpToRandomPos with LongJumpToPreferredBlock: on the ground, out of water and honey, it picks places
     * about it (by weight their squared distance; by the chance, those on a preferred block first) it may land on and
     * can't walk to within 8, works out a jump there (at 65 to 80 degrees, its jump strength times the multiplier at
     * most, clear all the way), looks there for 40 ticks and jumps.
     */
    public static class LongJumpToPreferredBlock<E extends EntityCreature> extends Behavior<E> {

        private static final int FIND_JUMP_TRIES = 20;
        private static final int PREPARE_JUMP_DURATION = 40;
        private static final int MIN_PATHFIND_DISTANCE_TO_VALID_JUMP = 8;
        private static final int[] ALLOWED_ANGLES = { 65, 70, 75, 80 };

        private final int minCooldown;
        private final int maxCooldown;
        private final int maxLongJumpHeight;
        private final int maxLongJumpWidth;
        private final float maxJumpVelocityMultiplier;
        private final String jumpSound;
        private final Predicate<int[]> preferredBlock;
        private final float preferredBlocksChance;
        private final BiPredicate<E, int[]> acceptableLandingSpot;
        /** (x, y, z, weight) of each place. */
        private List<int[]> jumpCandidates = new ArrayList<>();
        private final List<int[]> notPreferredJumpCandidates = new ArrayList<>();
        private boolean currentlyWantingPreferredOnes;
        private Vec3 initialPosition;
        private Vec3 chosenJump;
        private int findJumpTries;
        private long prepareJumpStart;

        public LongJumpToPreferredBlock(int minCooldown, int maxCooldown, int maxLongJumpHeight, int maxLongJumpWidth,
            float maxJumpVelocityMultiplier, String jumpSound, Predicate<int[]> preferredBlock,
            float preferredBlocksChance, BiPredicate<E, int[]> acceptableLandingSpot) {
            super(
                mem(
                    Memory.LOOK_TARGET,
                    REGISTERED,
                    Memory.LONG_JUMP_COOLDOWN_TICKS,
                    ABSENT,
                    Memory.LONG_JUMP_MID_JUMP,
                    ABSENT),
                200);
            this.minCooldown = minCooldown;
            this.maxCooldown = maxCooldown;
            this.maxLongJumpHeight = maxLongJumpHeight;
            this.maxLongJumpWidth = maxLongJumpWidth;
            this.maxJumpVelocityMultiplier = maxJumpVelocityMultiplier;
            this.jumpSound = jumpSound;
            this.preferredBlock = preferredBlock;
            this.preferredBlocksChance = preferredBlocksChance;
            this.acceptableLandingSpot = acceptableLandingSpot;
        }

        /** LongJumpToRandomPos.defaultAcceptableLandingSpot: a full opaque block under it, and no malus there. */
        public static boolean defaultAcceptableLandingSpot(EntityCreature body, int[] targetPos) {
            World level = body.worldObj;
            Block below = level.getBlock(targetPos[0], targetPos[1] - 1, targetPos[2]);
            return below.isOpaqueCube() && below.renderAsNormalBlock()
                && ai(body).getPathfindingMalus(
                    WalkNodeEvaluator.getPathTypeStatic(level, targetPos[0], targetPos[1], targetPos[2])) == 0.0F;
        }

        @Override
        protected boolean checkExtraStartConditions(World level, E body) {
            int[] p = blockPos(body);
            boolean canStart = body.onGround && !body.isInWater()
                && !body.handleLavaMovement()
                && ModBlocks.get("honey_block") != level.getBlock(p[0], p[1], p[2]);
            if (!canStart) {
                Brain.of(body)
                    .setMemory(
                        Memory.LONG_JUMP_COOLDOWN_TICKS,
                        sample(level.rand, this.minCooldown, this.maxCooldown) / 2);
            }
            return canStart;
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            boolean isValid = this.initialPosition != null && this.initialPosition.xCoord == body.posX
                && this.initialPosition.yCoord == body.posY
                && this.initialPosition.zCoord == body.posZ
                && this.findJumpTries > 0
                && !body.isInWater()
                && (this.chosenJump != null || !this.jumpCandidates.isEmpty());
            Brain<?> brain = Brain.of(body);
            if (!isValid && !brain.hasMemoryValue(Memory.LONG_JUMP_MID_JUMP)) {
                brain.setMemory(
                    Memory.LONG_JUMP_COOLDOWN_TICKS,
                    sample(level.rand, this.minCooldown, this.maxCooldown) / 2);
                brain.eraseMemory(Memory.LOOK_TARGET);
            }
            return isValid;
        }

        @Override
        protected void start(World level, E body, long timestamp) {
            this.chosenJump = null;
            this.findJumpTries = FIND_JUMP_TRIES;
            this.initialPosition = Vec3.createVectorHelper(body.posX, body.posY, body.posZ);
            int[] p = blockPos(body);
            List<int[]> candidates = new ArrayList<>();
            // BlockPos.betweenClosed: x first, then y, then z
            for (int z = p[2] - this.maxLongJumpWidth; z <= p[2] + this.maxLongJumpWidth; z++) {
                for (int y = p[1] - this.maxLongJumpHeight; y <= p[1] + this.maxLongJumpHeight; y++) {
                    for (int x = p[0] - this.maxLongJumpWidth; x <= p[0] + this.maxLongJumpWidth; x++) {
                        if (x != p[0] || y != p[1] || z != p[2]) {
                            double dx = x - p[0];
                            double dy = y - p[1];
                            double dz = z - p[2];
                            candidates
                                .add(new int[] { x, y, z, MathHelper.ceiling_double_int(dx * dx + dy * dy + dz * dz) });
                        }
                    }
                }
            }
            this.jumpCandidates = candidates;
            // LongJumpToPreferredBlock.start
            this.notPreferredJumpCandidates.clear();
            this.currentlyWantingPreferredOnes = body.getRNG()
                .nextFloat() < this.preferredBlocksChance;
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            if (this.chosenJump != null) {
                if (timestamp - this.prepareJumpStart >= PREPARE_JUMP_DURATION) {
                    body.rotationYaw = body.renderYawOffset;
                    ((LongJumper) body).setDiscardFriction(true);
                    double orgLength = this.chosenJump.lengthVector();
                    double lengthWithJumpBoost = orgLength + ((LongJumper) body).getJumpBoostPower();
                    double scale = lengthWithJumpBoost / orgLength;
                    body.motionX = this.chosenJump.xCoord * scale;
                    body.motionY = this.chosenJump.yCoord * scale;
                    body.motionZ = this.chosenJump.zCoord * scale;
                    body.isAirBorne = true;
                    Brain.of(body)
                        .setMemory(Memory.LONG_JUMP_MID_JUMP, Boolean.TRUE);
                    level.playSoundAtEntity(body, this.jumpSound, 1.0F, 1.0F);
                }
            } else {
                this.findJumpTries--;
                pickCandidate(level, body, timestamp);
            }
        }

        private void pickCandidate(World level, E body, long timestamp) {
            while (!this.jumpCandidates.isEmpty()) {
                int[] position = getJumpCandidate(level);
                if (position != null && isAcceptableLandingPosition(body, position)) {
                    Vec3 targetPosition = Vec3
                        .createVectorHelper(position[0] + 0.5D, position[1] + 0.5D, position[2] + 0.5D);
                    Vec3 jumpVector = calculateOptimalJumpVector(body, targetPosition);
                    if (jumpVector != null) {
                        Brain.of(body)
                            .setMemory(
                                Memory.LOOK_TARGET,
                                new PositionTracker.BlockPosTracker(position[0], position[1], position[2]));
                        Path path = ai(body).navigation
                            .createPath(position[0], position[1], position[2], 0, MIN_PATHFIND_DISTANCE_TO_VALID_JUMP);
                        if (path == null || !path.canReach()) {
                            this.chosenJump = jumpVector;
                            this.prepareJumpStart = timestamp;
                            return;
                        }
                    }
                }
            }
        }

        /** LongJumpToRandomPos.getJumpCandidate: one taken by weight. */
        private int[] randomCandidate(World level) {
            int total = 0;
            for (int[] c : this.jumpCandidates) {
                total += c[3];
            }
            if (total <= 0) {
                return null;
            }
            int selection = level.rand.nextInt(total);
            for (int i = 0; i < this.jumpCandidates.size(); i++) {
                int[] c = this.jumpCandidates.get(i);
                selection -= c[3];
                if (selection < 0) {
                    this.jumpCandidates.remove(i);
                    return c;
                }
            }
            return null;
        }

        /** LongJumpToPreferredBlock.getJumpCandidate: one on a preferred block if it wants them, else the rest. */
        private int[] getJumpCandidate(World level) {
            if (!this.currentlyWantingPreferredOnes) {
                return randomCandidate(level);
            }
            while (!this.jumpCandidates.isEmpty()) {
                int[] c = randomCandidate(level);
                if (c != null) {
                    if (this.preferredBlock.test(new int[] { c[0], c[1] - 1, c[2] })) {
                        return c;
                    }
                    this.notPreferredJumpCandidates.add(c);
                }
            }
            return !this.notPreferredJumpCandidates.isEmpty() ? this.notPreferredJumpCandidates.remove(0) : null;
        }

        private boolean isAcceptableLandingPosition(E body, int[] targetPos) {
            int[] p = blockPos(body);
            return !(p[0] == targetPos[0] && p[2] == targetPos[2]) && this.acceptableLandingSpot.test(body, targetPos);
        }

        private Vec3 calculateOptimalJumpVector(E body, Vec3 targetPos) {
            List<Integer> allowedAngles = new ArrayList<>();
            for (int a : ALLOWED_ANGLES) {
                allowedAngles.add(a);
            }
            Collections.shuffle(allowedAngles);
            // Attributes.JUMP_STRENGTH: 0.42 (1.7.10 has no such attribute)
            float maxJumpVelocity = (float) (0.42D * this.maxJumpVelocityMultiplier);
            for (int angle : allowedAngles) {
                Vec3 v = jumpVectorForAngle(body, targetPos, maxJumpVelocity, angle, true);
                if (v != null) {
                    return v;
                }
            }
            return null;
        }
    }

    /**
     * LongJumpUtil.calculateJumpVectorForAngle: the speed of a throw at the angle to land at the target (gravity 0.08),
     * none if over the most or (if asked) not clear along the way.
     */
    public static Vec3 jumpVectorForAngle(EntityCreature body, Vec3 targetPos, float maxJumpVelocity, int angle,
        boolean checkCollision) {
        double mx = body.posX;
        double my = body.boundingBox.minY;
        double mz = body.posZ;
        double px = targetPos.xCoord - mx;
        double pz = targetPos.zCoord - mz;
        double pl = Math.sqrt(px * px + pz * pz);
        if (pl < 1.0E-4D) {
            px = pz = 0.0D;
        } else {
            px = px / pl * 0.5D;
            pz = pz / pl * 0.5D;
        }
        double dx = targetPos.xCoord - px - mx;
        double dy = targetPos.yCoord - my;
        double dz = targetPos.zCoord - pz - mz;
        float angrad = angle * (float) Math.PI / 180.0F;
        double xzAng = Math.atan2(dz, dx);
        double r2 = dx * dx + dz * dz;
        double r = Math.sqrt(r2);
        double g = 0.08D;
        double sin2ang = Math.sin(2.0F * angrad);
        double cosangsqr = Math.pow(Math.cos(angrad), 2.0D);
        double sinangrad = Math.sin(angrad);
        double cosangrad = Math.cos(angrad);
        double sinxzAng = Math.sin(xzAng);
        double cosxzAng = Math.cos(xzAng);
        double v0sqr = r2 * g / (r * sin2ang - 2.0D * dy * cosangsqr);
        if (v0sqr < 0.0D) {
            return null;
        }
        double v0 = Math.sqrt(v0sqr);
        if (v0 > maxJumpVelocity) {
            return null;
        }
        double v0r = v0 * cosangrad;
        double v0y = v0 * sinangrad;
        if (checkCollision) {
            int samples = MathHelper.ceiling_double_int(r / v0r) * 2;
            double ri = 0.0D;
            double[] previous = null;
            for (int i = 0; i < samples - 1; i++) {
                ri += r / samples;
                double yi = sinangrad / cosangrad * ri
                    - Math.pow(ri, 2.0D) * g / (2.0D * v0sqr * Math.pow(cosangrad, 2.0D));
                double[] sample = { mx + ri * cosxzAng, my + yi, mz + ri * sinxzAng };
                if (previous != null && !isClearTransition(body, previous, sample)) {
                    return null;
                }
                previous = sample;
            }
        }
        return Vec3.createVectorHelper(v0r * cosxzAng * 0.95F, v0y * 0.95F, v0r * sinxzAng * 0.95F);
    }

    /** LongJumpUtil.isClearTransition: the mob's box fits all along between the points. */
    private static boolean isClearTransition(EntityCreature body, double[] p1, double[] p2) {
        double ddx = p2[0] - p1[0];
        double ddy = p2[1] - p1[1];
        double ddz = p2[2] - p1[2];
        double length = Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz);
        double minDimension = Math.min(body.width, body.height);
        int checks = MathHelper.ceiling_double_int(length / minDimension);
        double nx = length < 1.0E-4D ? 0.0D : ddx / length;
        double ny = length < 1.0E-4D ? 0.0D : ddy / length;
        double nz = length < 1.0E-4D ? 0.0D : ddz / length;
        double[] next = p1.clone();
        for (int i = 0; i < checks; i++) {
            if (i == checks - 1) {
                next = p2;
            } else {
                double step = minDimension * 0.9F;
                next = new double[] { next[0] + nx * step, next[1] + ny * step, next[2] + nz * step };
            }
            double hw = body.width / 2.0D;
            AxisAlignedBB box = AxisAlignedBB
                .getBoundingBox(next[0] - hw, next[1], next[2] - hw, next[0] + hw, next[1] + body.height, next[2] + hw);
            if (!body.worldObj.getCollidingBoundingBoxes(body, box)
                .isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** A block is one of these (references of the mod's data). */
    public static Predicate<int[]> blockIn(World world, List<String> refs) {
        return pos -> ModBlocks.isAnyBlock(refs, world, pos[0], pos[1], pos[2]);
    }

    // ------------------------------------------------------------------ fighting (the warden's)

    /**
     * MeleeAttack: a target within its melee reach that it sees is hit (the mob's doHurtTarget, its arm swung), looked
     * at, and the next hit waits the cooldown.
     */
    public static <E extends EntityCreature> OneShot<E> meleeAttack(int cooldownBetweenAttacks) {
        return OneShot.create(
            mem(
                Memory.LOOK_TARGET,
                REGISTERED,
                Memory.ATTACK_TARGET,
                PRESENT,
                Memory.ATTACK_COOLING_DOWN,
                ABSENT,
                Memory.NEAREST_VISIBLE_LIVING_ENTITIES,
                PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                EntityLivingBase target = brain.getMemory(Memory.ATTACK_TARGET)
                    .get();
                if (!Goals.isWithinMeleeAttackRange(body, target) || !brain.getMemory(
                    Memory.NEAREST_VISIBLE_LIVING_ENTITIES)
                    .get()
                    .contains(target)) {
                    return false;
                }
                brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(target, true));
                body.swingItem();
                ((MeleeMob) body).doHurtTarget(target);
                brain.setMemoryWithExpiry(Memory.ATTACK_COOLING_DOWN, Boolean.TRUE, cooldownBetweenAttacks);
                return true;
            });
    }

    /** A mob of its own Mob.doHurtTarget (MeleeAttack's hit). */
    public interface MeleeMob {

        boolean doHurtTarget(net.minecraft.entity.Entity target);
    }

    /**
     * SetWalkTargetFromAttackTargetIfTargetOutOfReach: a seen target within reach stops the walk; else it walks to
     * it, looking at it.
     */
    public static <E extends EntityCreature> OneShot<E> setWalkTargetFromAttackTargetIfTargetOutOfReach(
        float speedModifier) {
        return setWalkTargetFromAttackTargetIfTargetOutOfReach(mob -> speedModifier);
    }

    /** SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(speedModifier): the speed by the mob. */
    public static <E extends EntityCreature> OneShot<E> setWalkTargetFromAttackTargetIfTargetOutOfReach(
        Function<E, Float> speedModifier) {
        return OneShot.create(
            mem(
                Memory.WALK_TARGET,
                REGISTERED,
                Memory.LOOK_TARGET,
                REGISTERED,
                Memory.ATTACK_TARGET,
                PRESENT,
                Memory.NEAREST_VISIBLE_LIVING_ENTITIES,
                REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                EntityLivingBase target = brain.getMemory(Memory.ATTACK_TARGET)
                    .get();
                if (entityIsVisible(brain, target) && Goals.isWithinMeleeAttackRange(body, target)) {
                    brain.eraseMemory(Memory.WALK_TARGET);
                } else {
                    brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(target, true));
                    brain.setMemory(
                        Memory.WALK_TARGET,
                        new WalkTarget(new PositionTracker.EntityTracker(target, false), speedModifier.apply(body), 0));
                }
                return true;
            });
    }

    /** StopAttackingIfTargetInvalid.create(stopAttackingWhen, onTargetErased, canGrowTiredOfTryingToReachTarget). */
    public static <E extends EntityCreature> OneShot<E> stopAttackingIfTargetInvalid(
        java.util.function.BiPredicate<E, EntityLivingBase> canAttack,
        java.util.function.BiPredicate<E, EntityLivingBase> stopAttackingWhen,
        java.util.function.BiConsumer<E, EntityLivingBase> onTargetErased, boolean canGrowTired) {
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, PRESENT, Memory.CANT_REACH_WALK_TARGET_SINCE, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                EntityLivingBase target = brain.getMemory(Memory.ATTACK_TARGET)
                    .get();
                Optional<Long> cantReachSince = brain.getMemory(Memory.CANT_REACH_WALK_TARGET_SINCE);
                boolean tired = canGrowTired && cantReachSince.isPresent()
                    && body.worldObj.getTotalWorldTime() - cantReachSince.get() > 200L;
                if (canAttack.test(body, target) && !tired
                    && target.isEntityAlive()
                    && target.worldObj == body.worldObj
                    && !stopAttackingWhen.test(body, target)) {
                    return true;
                }
                onTargetErased.accept(body, target);
                brain.eraseMemory(Memory.ATTACK_TARGET);
                return true;
            });
    }

    /** SetEntityLookTarget.create(predicate, maxDist): the nearest seen one within the distance, looked at. */
    public static <E extends EntityCreature> OneShot<E> setEntityLookTarget(Predicate<EntityLivingBase> predicate,
        float maxDist) {
        float maxDistSqr = maxDist * maxDist;
        return OneShot.create(
            mem(Memory.LOOK_TARGET, ABSENT, Memory.NEAREST_VISIBLE_LIVING_ENTITIES, PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                Optional<EntityLivingBase> target = brain.getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES)
                    .get()
                    .findClosest(
                        predicate.and(
                            mob -> mob.getDistanceSqToEntity(body) <= maxDistSqr && body.riddenByEntity != mob));
                if (!target.isPresent()) {
                    return false;
                }
                brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(target.get(), true));
                return true;
            });
    }

    /** GoToTargetLocation: not yet within the distance of the place, it walks to one of the 9 around it. */
    public static <E extends EntityCreature> OneShot<E> goToTargetLocation(Memory<int[]> location, int closeEnoughDist,
        float speedModifier) {
        return OneShot.create(
            mem(
                location,
                PRESENT,
                Memory.ATTACK_TARGET,
                ABSENT,
                Memory.WALK_TARGET,
                ABSENT,
                Memory.LOOK_TARGET,
                REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                int[] p = Brain.of(body)
                    .getMemory(location)
                    .get();
                int[] here = blockPos(body);
                double dx = p[0] - here[0];
                double dy = p[1] - here[1];
                double dz = p[2] - here[2];
                if (dx * dx + dy * dy + dz * dz >= closeEnoughDist * closeEnoughDist) {
                    Random random = level.rand;
                    setWalkAndLookTargetMemories(
                        body,
                        new PositionTracker.BlockPosTracker(
                            p[0] + random.nextInt(3) - 1,
                            p[1],
                            p[2] + random.nextInt(3) - 1),
                        speedModifier,
                        closeEnoughDist);
                }
                return true;
            });
    }

    /** DoNothing: runs a random time between both, doing nothing. */
    public static final class DoNothing<E extends EntityCreature> implements BehaviorControl<E> {

        private final int minDuration;
        private final int maxDuration;
        private Status status = Status.STOPPED;
        private long endTimestamp;

        public DoNothing(int minDuration, int maxDuration) {
            this.minDuration = minDuration;
            this.maxDuration = maxDuration;
        }

        @Override
        public Status getStatus() {
            return this.status;
        }

        @Override
        public java.util.Set<Memory<?>> getRequiredMemories() {
            return java.util.Collections.emptySet();
        }

        @Override
        public boolean tryStart(World level, E body, long timestamp) {
            this.status = Status.RUNNING;
            this.endTimestamp = timestamp + this.minDuration
                + level.rand.nextInt(this.maxDuration + 1 - this.minDuration);
            return true;
        }

        @Override
        public void tickOrStop(World level, E body, long timestamp) {
            if (timestamp > this.endTimestamp) {
                doStop(level, body, timestamp);
            }
        }

        @Override
        public void doStop(World level, E body, long timestamp) {
            this.status = Status.STOPPED;
        }
    }

    /** Swim: in water (or lava) it jumps by the chance a tick. */
    public static class Swim<E extends EntityCreature> extends Behavior<E> {

        private final float chance;

        public Swim(float chance) {
            super(java.util.Collections.<Memory<?>, Memory.Status>emptyMap());
            this.chance = chance;
        }

        @Override
        protected boolean checkExtraStartConditions(World level, E body) {
            return body.isInWater() || body.handleLavaMovement();
        }

        @Override
        protected boolean canStillUse(World level, E body, long timestamp) {
            return checkExtraStartConditions(level, body);
        }

        @Override
        protected void tick(World level, E body, long timestamp) {
            if (body.getRNG()
                .nextFloat() < this.chance) {
                ai(body).jump();
            }
        }
    }

    // ------------------------------------------------------------------ the hoglin's

    /**
     * BecomePassiveIfMemoryPresent: while the memory is there and it is not yet pacified, it is for the time and
     * forgets its attack target.
     */
    public static <E extends EntityCreature> OneShot<E> becomePassiveIfMemoryPresent(Memory<?> pacifyingMemory,
        int pacifyDuration) {
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, REGISTERED, Memory.PACIFIED, ABSENT, pacifyingMemory, PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                brain.setMemoryWithExpiry(Memory.PACIFIED, Boolean.TRUE, pacifyDuration);
                brain.eraseMemory(Memory.ATTACK_TARGET);
                return true;
            });
    }

    /** SetWalkTargetAwayFrom.pos: away from a block (the bottom middle of it). */
    public static <E extends EntityCreature> OneShot<E> setWalkTargetAwayFromPos(Memory<int[]> memory,
        float speedModifier, int desiredDistance, boolean interruptCurrentWalk) {
        return setWalkTargetAwayFrom(
            memory,
            speedModifier,
            desiredDistance,
            interruptCurrentWalk,
            p -> Vec3.createVectorHelper(p[0] + 0.5D, p[1], p[2] + 0.5D));
    }

    /** SetWalkTargetAwayFrom.entity: away from an entity (its feet). */
    public static <E extends EntityCreature, T extends net.minecraft.entity.Entity> OneShot<E> setWalkTargetAwayFromEntity(
        Memory<T> memory, float speedModifier, int desiredDistance, boolean interruptCurrentWalk) {
        return setWalkTargetAwayFrom(
            memory,
            speedModifier,
            desiredDistance,
            interruptCurrentWalk,
            e -> Vec3.createVectorHelper(e.posX, e.boundingBox.minY, e.posZ));
    }

    /**
     * SetWalkTargetAwayFrom: nearer to it than the distance, it walks to a place up to 16 away from it (LandRandomPos,
     * 10 tries); a walk it has goes on unless it should interrupt it, or keeps going if of the same speed and not
     * toward it.
     */
    private static <E extends EntityCreature, T> OneShot<E> setWalkTargetAwayFrom(Memory<T> walkAwayFromMemory,
        float speedModifier, int desiredDistance, boolean interruptCurrentWalk, Function<T, Vec3> toPosition) {
        return OneShot.create(
            mem(Memory.WALK_TARGET, REGISTERED, walkAwayFromMemory, PRESENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                Optional<WalkTarget> target = brain.getMemory(Memory.WALK_TARGET);
                if (target.isPresent() && !interruptCurrentWalk) {
                    return false;
                }
                double bx = body.posX, by = body.boundingBox.minY, bz = body.posZ;
                Vec3 avoidPosition = toPosition.apply(
                    brain.getMemory(walkAwayFromMemory)
                        .get());
                double ax = avoidPosition.xCoord - bx, ay = avoidPosition.yCoord - by, az = avoidPosition.zCoord - bz;
                if (!(ax * ax + ay * ay + az * az < (double) desiredDistance * desiredDistance)) {
                    return false;
                }
                if (target.isPresent() && target.get()
                    .getSpeedModifier() == speedModifier) {
                    Vec3 current = target.get()
                        .getTarget()
                        .currentPosition();
                    double cx = current.xCoord - bx, cy = current.yCoord - by, cz = current.zCoord - bz;
                    if (cx * ax + cy * ay + cz * az < 0.0D) {
                        return false;
                    }
                }
                for (int j = 0; j < 10; j++) {
                    Vec3 fleeToPos = RandomPos.landPosAway((AiMob) body, 16, 7, avoidPosition);
                    if (fleeToPos != null) {
                        brain.setMemory(Memory.WALK_TARGET, new WalkTarget(fleeToPos, speedModifier, 0));
                        break;
                    }
                }
                return true;
            });
    }

    /**
     * BabyFollowAdult: a baby between the least and the most (plus 1) of the range from the nearest adult walks to it
     * (to within the least less 1), looking at it.
     */
    public static <E extends EntityCreature> OneShot<E> babyFollowAdult(int minRange, int maxRange,
        float speedModifier) {
        return OneShot.create(
            mem(Memory.NEAREST_VISIBLE_ADULT, PRESENT, Memory.LOOK_TARGET, REGISTERED, Memory.WALK_TARGET, ABSENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                if (!body.isChild()) {
                    return false;
                }
                Brain<?> brain = Brain.of(body);
                EntityLivingBase adult = brain.getMemory(Memory.NEAREST_VISIBLE_ADULT)
                    .get();
                double d = body.getDistanceSqToEntity(adult);
                if (d < (maxRange + 1.0D) * (maxRange + 1.0D) && !(d < (double) minRange * minRange)) {
                    brain.setMemory(
                        Memory.WALK_TARGET,
                        new WalkTarget(
                            new PositionTracker.EntityTracker(adult, false, false),
                            speedModifier,
                            minRange - 1));
                    brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(adult, true, false));
                    return true;
                }
                return false;
            });
    }

    /**
     * BabyFollowAdult.create(followRange, speedModifier, nearestVisibleType, targetEye): as above, the one it follows
     * from a memory of its own (the ghastling's nearest player too), walked to and looked at by the eyes if asked.
     */
    public static <E extends EntityCreature> OneShot<E> babyFollowAdult(int minRange, int maxRange,
        Function<E, Float> speedModifier, Memory<? extends EntityLivingBase> nearestVisibleType, boolean targetEye) {
        return OneShot.create(
            mem(nearestVisibleType, PRESENT, Memory.LOOK_TARGET, REGISTERED, Memory.WALK_TARGET, ABSENT),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                if (!body.isChild()) {
                    return false;
                }
                Brain<?> brain = Brain.of(body);
                EntityLivingBase adult = brain.getMemory(nearestVisibleType)
                    .get();
                double d = body.getDistanceSqToEntity(adult);
                if (d < (maxRange + 1.0D) * (maxRange + 1.0D) && !(d < (double) minRange * minRange)) {
                    brain.setMemory(
                        Memory.WALK_TARGET,
                        new WalkTarget(
                            new PositionTracker.EntityTracker(adult, targetEye, targetEye),
                            speedModifier.apply(body),
                            minRange - 1));
                    brain.setMemory(Memory.LOOK_TARGET, new PositionTracker.EntityTracker(adult, true, targetEye));
                    return true;
                }
                return false;
            });
    }

    /** EraseMemoryIf: the memory is forgotten when the test holds. */
    public static <E extends EntityCreature> OneShot<E> eraseMemoryIf(Predicate<E> predicate, Memory<?> memoryType) {
        return OneShot.create(mem(memoryType, PRESENT), (OneShot.Trigger<E>) (level, body, timestamp) -> {
            if (predicate.test(body)) {
                Brain.of(body)
                    .eraseMemory(memoryType);
                return true;
            }
            return false;
        });
    }

    /** BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget. */
    public static boolean isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(EntityCreature body,
        EntityLivingBase otherTarget, double howMuchFurtherAway) {
        Optional<EntityLivingBase> current = Brain.of(body)
            .getMemory(Memory.ATTACK_TARGET);
        if (!current.isPresent()) {
            return false;
        }
        double toCurrent = distSqrFeet(body, current.get());
        double toOther = distSqrFeet(body, otherTarget);
        return toOther > toCurrent + howMuchFurtherAway * howMuchFurtherAway;
    }

    /** BehaviorUtils.getNearestTarget: the nearer of the remembered one (if any) and the other. */
    public static EntityLivingBase getNearestTarget(EntityCreature body, Optional<EntityLivingBase> target1,
        EntityLivingBase target2) {
        if (!target1.isPresent()) {
            return target2;
        }
        return distSqrFeet(body, target1.get()) < distSqrFeet(body, target2) ? target1.get() : target2;
    }

    /** distanceToSqr of the other's position (its feet). */
    private static double distSqrFeet(EntityCreature body, EntityLivingBase other) {
        double dx = other.posX - body.posX;
        double dy = other.boundingBox.minY - body.boundingBox.minY;
        double dz = other.posZ - body.posZ;
        return dx * dx + dy * dy + dz * dz;
    }

    /** StopAttackingIfTargetInvalid.create(onTargetErased): the mob's canAttack, never stopped otherwise, tiring. */
    public static <E extends EntityCreature> OneShot<E> stopAttackingIfTargetInvalid(
        java.util.function.BiConsumer<E, EntityLivingBase> onTargetErased) {
        return stopAttackingIfTargetInvalid((b, t) -> Goals.canAttack(t), (b, t) -> false, onTargetErased, true);
    }

    /**
     * ValidatePlayDead: its play dead ticks count down; at 0 they are forgotten, with who hurt it, and it goes back to
     * its default activity.
     */
    public static <E extends EntityCreature> OneShot<E> validatePlayDead() {
        return OneShot.create(
            mem(Memory.PLAY_DEAD_TICKS, PRESENT, Memory.HURT_BY_ENTITY, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                Brain<?> brain = Brain.of(body);
                int ticks = brain.getMemory(Memory.PLAY_DEAD_TICKS)
                    .get();
                if (ticks <= 0) {
                    brain.eraseMemory(Memory.PLAY_DEAD_TICKS);
                    brain.eraseMemory(Memory.HURT_BY_ENTITY);
                    brain.useDefaultActivity();
                } else {
                    brain.setMemory(Memory.PLAY_DEAD_TICKS, ticks - 1);
                }
                return true;
            });
    }

    /**
     * TryFindLiquid (of water): out of water, without a target, every 40 ticks it goes to a water block within the
     * range (not straight up or down): the first with air over it, else the first not within 1.5 of it. While it
     * waits, the wait is put 22 ticks on from then (26.3's own).
     */
    public static <E extends EntityCreature> OneShot<E> tryFindLiquid(int range, float speedModifier) {
        long[] nextOkStartTime = { 0L };
        return OneShot.create(
            mem(Memory.ATTACK_TARGET, ABSENT, Memory.WALK_TARGET, ABSENT, Memory.LOOK_TARGET, REGISTERED),
            (OneShot.Trigger<E>) (level, body, timestamp) -> {
                int[] p = blockPos(body);
                if (RandomPos.isWater(level, p[0], p[1], p[2])) {
                    return false;
                }
                if (timestamp < nextOkStartTime[0]) {
                    nextOkStartTime[0] = timestamp + 20L + 2L;
                    return true;
                }
                int[] found = null;
                for (int[] d : ManhattanBox.offsets(range)) {
                    if (d[0] == 0 && d[2] == 0) {
                        continue;
                    }
                    int x = p[0] + d[0];
                    int y = p[1] + d[1];
                    int z = p[2] + d[2];
                    // a LiquidBlock of water (not a waterlogged block)
                    if (level.getBlock(x, y, z)
                        .getMaterial() != net.minecraft.block.material.Material.water) {
                        continue;
                    }
                    if (level.isAirBlock(x, y + 1, z)) {
                        found = new int[] { x, y, z };
                        break;
                    }
                    double cx = x + 0.5D - body.posX;
                    double cy = y + 0.5D - body.posY;
                    double cz = z + 0.5D - body.posZ;
                    if (found == null && !(cx * cx + cy * cy + cz * cz < 1.5D * 1.5D)) {
                        found = new int[] { x, y, z };
                    }
                }
                if (found != null) {
                    PositionTracker.BlockPosTracker t = new PositionTracker.BlockPosTracker(found[0], found[1], found[2]);
                    Brain<?> brain = Brain.of(body);
                    brain.setMemory(Memory.LOOK_TARGET, t);
                    brain.setMemory(Memory.WALK_TARGET, new WalkTarget(t, speedModifier, 0));
                }
                nextOkStartTime[0] = timestamp + 40L;
                return true;
            });
    }
}
