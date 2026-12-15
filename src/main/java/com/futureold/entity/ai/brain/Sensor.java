package com.futureold.entity.ai.brain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.futureold.entity.ai.AiMob;
import com.futureold.entity.ai.Goals;
import com.futureold.entity.ai.MobAi;

/**
 * 26.3's Sensor: every 20 ticks (from a random start) it fills its memories of the brain; with the targeting tests of
 * the sensors (TargetingConditions of the mob's follow range), and the sensors the mod's brains use.
 */
public abstract class Sensor<E extends EntityCreature> {

    private static final int DEFAULT_SCAN_RATE = 20;

    private final int scanRate;
    private long timeToTick;

    protected Sensor() {
        this(DEFAULT_SCAN_RATE);
    }

    protected Sensor(int scanRate) {
        this.scanRate = scanRate;
    }

    public void randomlyDelayStart(Random random) {
        this.timeToTick = random.nextInt(this.scanRate);
    }

    public final void tick(World level, E body) {
        if (--this.timeToTick <= 0L) {
            this.timeToTick = this.scanRate;
            doTick(level, body);
        }
    }

    protected abstract void doTick(World level, E body);

    public abstract Set<Memory<?>> requires();

    private static MobAi ai(EntityCreature body) {
        return ((AiMob) body).ai();
    }

    /** isEntityTargetable: not as an enemy, within the follow range, seen (invisible ones less, unless its target). */
    public static boolean isEntityTargetable(EntityCreature body, EntityLivingBase entity) {
        boolean target = Brain.of(body)
            .isMemoryValue(Memory.ATTACK_TARGET, entity);
        return Goals.test(ai(body), entity, false, ai(body).followRange(), true, !target, null);
    }

    /** isEntityAttackable: as an enemy, within the follow range, seen (invisible ones less, unless its target). */
    public static boolean isEntityAttackable(EntityCreature body, EntityLivingBase target) {
        boolean current = Brain.of(body)
            .isMemoryValue(Memory.ATTACK_TARGET, target);
        return Goals.test(ai(body), target, true, ai(body).followRange(), true, !current, null);
    }

    /** isEntityAttackableIgnoringLineOfSight: as an enemy, within the follow range, seen or not. */
    public static boolean isEntityAttackableIgnoringLineOfSight(EntityCreature body, EntityLivingBase target) {
        boolean current = Brain.of(body)
            .isMemoryValue(Memory.ATTACK_TARGET, target);
        return Goals.test(ai(body), target, true, ai(body).followRange(), false, !current, null);
    }

    private static Set<Memory<?>> memories(Memory<?>... types) {
        return new HashSet<>(Arrays.asList(types));
    }

    /** NearestLivingEntitySensor: the living ones in the follow range about it, nearest first, and the visible ones. */
    public static class NearestLivingEntities<E extends EntityCreature> extends Sensor<E> {

        @Override
        protected void doTick(World level, E body) {
            double followRange = ai(body).followRange();
            List<EntityLivingBase> living = new ArrayList<>();
            for (Object o : level.getEntitiesWithinAABBExcludingEntity(
                body,
                body.boundingBox.expand(followRange, followRange, followRange))) {
                if (o instanceof EntityLivingBase && ((EntityLivingBase) o).isEntityAlive()) {
                    living.add((EntityLivingBase) o);
                }
            }
            living.sort((a, b) -> Double.compare(body.getDistanceSqToEntity(a), body.getDistanceSqToEntity(b)));
            Brain<?> brain = Brain.of(body);
            brain.setMemory(Memory.NEAREST_LIVING_ENTITIES, living);
            brain.setMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES, new NearestVisibleLivingEntities(body, living));
        }

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.NEAREST_LIVING_ENTITIES, Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
        }
    }

    /**
     * PlayerSensor: the players within the follow range, nearest first; of them the nearest it can target, and those
     * (and the nearest) it can attack; no spectators.
     */
    public static class Players<E extends EntityCreature> extends Sensor<E> {

        @Override
        public Set<Memory<?>> requires() {
            return memories(
                Memory.NEAREST_PLAYERS,
                Memory.NEAREST_VISIBLE_PLAYER,
                Memory.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
                Memory.NEAREST_VISIBLE_ATTACKABLE_PLAYERS);
        }

        @Override
        protected void doTick(World level, E body) {
            double followRange = ai(body).followRange();
            List<EntityPlayer> players = new ArrayList<>();
            for (Object o : level.playerEntities) {
                EntityPlayer p = (EntityPlayer) o;
                if (body.getDistanceSqToEntity(p) < followRange * followRange
                    && !com.futureold.spectator.Spectators.is(p)) {
                    players.add(p);
                }
            }
            players.sort((a, b) -> Double.compare(body.getDistanceSqToEntity(a), body.getDistanceSqToEntity(b)));
            Brain<?> brain = Brain.of(body);
            brain.setMemory(Memory.NEAREST_PLAYERS, players);
            List<EntityPlayer> visible = new ArrayList<>();
            for (EntityPlayer p : players) {
                if (isEntityTargetable(body, p)) {
                    visible.add(p);
                }
            }
            brain.setMemory(Memory.NEAREST_VISIBLE_PLAYER, Optional.ofNullable(visible.isEmpty() ? null : visible.get(0)));
            List<EntityPlayer> attackable = new ArrayList<>();
            for (EntityPlayer p : visible) {
                if (isEntityAttackable(body, p)) {
                    attackable.add(p);
                }
            }
            brain.setMemory(Memory.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, attackable);
            brain.setMemory(
                Memory.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
                Optional.ofNullable(attackable.isEmpty() ? null : attackable.get(0)));
        }
    }

    /** AdultSensor: the nearest visible one of its own kind that is not a baby. */
    public static class Adult<E extends EntityCreature> extends Sensor<E> {

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.NEAREST_VISIBLE_ADULT, Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
        }

        @Override
        protected void doTick(World level, E body) {
            Brain<?> brain = Brain.of(body);
            Optional<NearestVisibleLivingEntities> visible = brain.getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
            if (visible.isPresent()) {
                brain.setMemory(
                    Memory.NEAREST_VISIBLE_ADULT,
                    visible.get()
                        .findClosest(e -> e.getClass() == body.getClass() && !e.isChild()));
            }
        }
    }

    /**
     * AdultSensorAnyType: the nearest visible one of the followable friendly mobs (EntityTypeTags
     * FOLLOWABLE_FRIENDLY_MOBS, the test given) that is not a baby.
     */
    public static class AdultAnyType<E extends EntityCreature> extends Sensor<E> {

        private final Predicate<EntityLivingBase> followable;

        public AdultAnyType(Predicate<EntityLivingBase> followable) {
            this.followable = followable;
        }

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.NEAREST_VISIBLE_ADULT, Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
        }

        @Override
        protected void doTick(World level, E body) {
            Brain<?> brain = Brain.of(body);
            Optional<NearestVisibleLivingEntities> visible = brain.getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
            if (visible.isPresent()) {
                brain.setMemory(
                    Memory.NEAREST_VISIBLE_ADULT,
                    visible.get()
                        .findClosest(e -> this.followable.test(e) && !e.isChild()));
            }
        }
    }

    /** HurtBySensor: what hurt it last (within 2 s), and the living one that did while it is alive here. */
    public static class HurtBy<E extends EntityCreature> extends Sensor<E> {

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.HURT_BY, Memory.HURT_BY_ENTITY);
        }

        @Override
        protected void doTick(World level, E body) {
            Brain<?> brain = Brain.of(body);
            DamageSource damageSource = ai(body).getLastDamageSource();
            if (damageSource != null) {
                brain.setMemory(Memory.HURT_BY, damageSource);
                if (damageSource.getEntity() instanceof EntityLivingBase) {
                    brain.setMemory(Memory.HURT_BY_ENTITY, (EntityLivingBase) damageSource.getEntity());
                }
            } else {
                brain.eraseMemory(Memory.HURT_BY);
            }
            Optional<EntityLivingBase> by = brain.getMemory(Memory.HURT_BY_ENTITY);
            if (by.isPresent() && (!by.get()
                .isEntityAlive() || by.get().worldObj != level)) {
                brain.eraseMemory(Memory.HURT_BY_ENTITY);
            }
        }
    }

    /** IsInWaterSensor. */
    public static class IsInWater<E extends EntityCreature> extends Sensor<E> {

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.IS_IN_WATER);
        }

        @Override
        protected void doTick(World level, E body) {
            if (body.isInWater()) {
                Brain.of(body)
                    .setMemory(Memory.IS_IN_WATER, Boolean.TRUE);
            } else {
                Brain.of(body)
                    .eraseMemory(Memory.IS_IN_WATER);
            }
        }
    }

    /**
     * TemptingSensor: the nearest player within the tempt range (seen or not; invisible ones less) holding what tempts
     * it, not riding it (1.7.10 holds one item, 26.3's main hand).
     */
    public static class Tempting<E extends EntityCreature> extends Sensor<E> {

        private final Predicate<ItemStack> temptations;
        private final double temptRange;

        public Tempting(Predicate<ItemStack> temptations, double temptRange) {
            this.temptations = temptations;
            this.temptRange = temptRange;
        }

        @Override
        protected void doTick(World level, E body) {
            EntityPlayer best = null;
            double bestDist = 0.0D;
            for (Object o : level.playerEntities) {
                EntityPlayer p = (EntityPlayer) o;
                ItemStack held = p.getHeldItem();
                if (Goals.test(ai(body), p, false, this.temptRange, false, true, null) && held != null
                    && this.temptations.test(held)
                    && body.riddenByEntity != p) {
                    double d = body.getDistanceSqToEntity(p);
                    if (best == null || d < bestDist) {
                        best = p;
                        bestDist = d;
                    }
                }
            }
            if (best != null) {
                Brain.of(body)
                    .setMemory(Memory.TEMPTING_PLAYER, best);
            } else {
                Brain.of(body)
                    .eraseMemory(Memory.TEMPTING_PLAYER);
            }
        }

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.TEMPTING_PLAYER);
        }
    }

    /**
     * NearestVisibleLivingEntitySensor: the nearest visible living one that matches, as its memory (of those the
     * nearest living entities sensor found).
     */
    public abstract static class NearestVisibleLivingEntity<E extends EntityCreature> extends Sensor<E> {

        protected abstract boolean isMatchingEntity(E body, EntityLivingBase mob);

        protected abstract Memory<EntityLivingBase> getMemoryToSet();

        @Override
        public Set<Memory<?>> requires() {
            return memories(getMemoryToSet(), Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
        }

        @Override
        protected void doTick(World level, E body) {
            Brain<?> brain = Brain.of(body);
            Optional<NearestVisibleLivingEntities> visible = brain.getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
            brain.setMemory(
                getMemoryToSet(),
                visible.isPresent() ? visible.get()
                    .findClosest(mob -> isMatchingEntity(body, mob)) : Optional.<EntityLivingBase>empty());
        }
    }

    /**
     * FrogAttackablesSensor: the nearest visible one it may attack and eat (Frog.canEat), within 10, that is not one
     * its tongue found unreachable.
     */
    public static class FrogAttackables<E extends EntityCreature> extends NearestVisibleLivingEntity<E> {

        public static final float TARGET_DETECTION_DISTANCE = 10.0F;
        private final Predicate<EntityLivingBase> canEat;

        public FrogAttackables(Predicate<EntityLivingBase> canEat) {
            this.canEat = canEat;
        }

        @Override
        protected boolean isMatchingEntity(E body, EntityLivingBase mob) {
            return isEntityAttackable(body, mob) && this.canEat.test(mob)
                && !isUnreachableAttackTarget(body, mob)
                && mob.getDistanceSqToEntity(body) < TARGET_DETECTION_DISTANCE * TARGET_DETECTION_DISTANCE;
        }

        private boolean isUnreachableAttackTarget(E body, EntityLivingBase mob) {
            List<UUID> unreachable = Brain.of(body)
                .getMemory(Memory.UNREACHABLE_TONGUE_TARGETS)
                .orElse(Collections.emptyList());
            return unreachable.contains(mob.getUniqueID());
        }

        @Override
        protected Memory<EntityLivingBase> getMemoryToSet() {
            return Memory.NEAREST_ATTACKABLE;
        }

        @Override
        public Set<Memory<?>> requires() {
            Set<Memory<?>> set = super.requires();
            set.add(Memory.UNREACHABLE_TONGUE_TARGETS);
            return set;
        }
    }

    /**
     * AxolotlAttackablesSensor: the nearest visible one within 8 in water that it may attack, of
     * axolotl_always_hostiles, or of axolotl_hunt_targets while it has no hunting cooldown (the tests given).
     */
    public static class AxolotlAttackables<E extends EntityCreature> extends NearestVisibleLivingEntity<E> {

        public static final float TARGET_DETECTION_DISTANCE = 8.0F;
        private final Predicate<EntityLivingBase> alwaysHostile;
        private final Predicate<EntityLivingBase> huntTarget;

        public AxolotlAttackables(Predicate<EntityLivingBase> alwaysHostile, Predicate<EntityLivingBase> huntTarget) {
            this.alwaysHostile = alwaysHostile;
            this.huntTarget = huntTarget;
        }

        @Override
        protected boolean isMatchingEntity(E body, EntityLivingBase mob) {
            return mob.getDistanceSqToEntity(body) <= 64.0D && mob.isInWater()
                && (this.alwaysHostile.test(mob) || isHuntTarget(body, mob))
                && isEntityAttackable(body, mob);
        }

        private boolean isHuntTarget(E body, EntityLivingBase mob) {
            return !Brain.of(body)
                .hasMemoryValue(Memory.HAS_HUNTING_COOLDOWN) && this.huntTarget.test(mob);
        }

        @Override
        protected Memory<EntityLivingBase> getMemoryToSet() {
            return Memory.NEAREST_ATTACKABLE;
        }

        @Override
        public Set<Memory<?>> requires() {
            Set<Memory<?>> set = super.requires();
            set.add(Memory.HAS_HUNTING_COOLDOWN);
            return set;
        }
    }

    /** A mob of its own Mob.wantsToPickUp (NearestItemSensor asks it). */
    public interface ItemWanter {

        boolean wantsToPickUp(net.minecraft.item.ItemStack stack);

        /**
         * Mob.canPickUpLoot as GoToWantedItem asks it: 1.7.10's flag, unless the mob picks up by its own code with the
         * flag left off (so 1.7.10's looting does not take armor and weapons into its equipment).
         */
        default boolean picksUpLoot() {
            return ((net.minecraft.entity.EntityLiving) this).canPickUpLoot();
        }
    }

    /**
     * NearestItemSensor: the nearest item within 32 sideways and 16 up and down that it wants, within 32 and in its
     * line of sight.
     */
    public static class NearestItems<E extends EntityCreature> extends Sensor<E> {

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.NEAREST_VISIBLE_WANTED_ITEM);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void doTick(World level, E body) {
            List<net.minecraft.entity.item.EntityItem> items = new ArrayList<>(
                (List<net.minecraft.entity.item.EntityItem>) level.getEntitiesWithinAABB(
                    net.minecraft.entity.item.EntityItem.class,
                    body.boundingBox.expand(32.0D, 16.0D, 32.0D)));
            items.sort((a, b) -> Double.compare(body.getDistanceSqToEntity(a), body.getDistanceSqToEntity(b)));
            net.minecraft.entity.item.EntityItem found = null;
            for (net.minecraft.entity.item.EntityItem item : items) {
                if (!item.isDead && item.getEntityItem() != null
                    && ((ItemWanter) body).wantsToPickUp(item.getEntityItem())
                    && Behaviors.closerThan(item, body, 32.0D)
                    && body.canEntityBeSeen(item)) {
                    found = item;
                    break;
                }
            }
            Brain.of(body)
                .setMemory(Memory.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(found));
        }
    }
    /**
     * MobSensor: every scan, while the mob is ready, a living one near it (nearest_living_entities) that passes the
     * test sets the memory (true) for its time to live; not ready, the memory is forgotten.
     */
    public static class MobSensor<E extends EntityCreature> extends Sensor<E> {

        private final BiPredicate<E, EntityLivingBase> mobTest;
        private final Predicate<E> readyTest;
        private final Memory<Boolean> toSet;
        private final int memoryTimeToLive;

        public MobSensor(int scanRate, BiPredicate<E, EntityLivingBase> mobTest, Predicate<E> readyTest,
            Memory<Boolean> toSet, int memoryTimeToLive) {
            super(scanRate);
            this.mobTest = mobTest;
            this.readyTest = readyTest;
            this.toSet = toSet;
            this.memoryTimeToLive = memoryTimeToLive;
        }

        @Override
        protected void doTick(World level, E body) {
            if (!this.readyTest.test(body)) {
                Brain.of(body)
                    .eraseMemory(this.toSet);
            } else {
                checkForMobsNearby(body);
            }
        }

        @Override
        public Set<Memory<?>> requires() {
            return memories(Memory.NEAREST_LIVING_ENTITIES, this.toSet);
        }

        private void checkForMobsNearby(E body) {
            Brain<?> brain = Brain.of(body);
            Optional<List<EntityLivingBase>> living = brain.getMemory(Memory.NEAREST_LIVING_ENTITIES);
            if (living.isPresent() && living.get()
                .stream()
                .anyMatch(entity -> this.mobTest.test(body, entity))) {
                brain.setMemoryWithExpiry(this.toSet, Boolean.TRUE, this.memoryTimeToLive);
            }
        }
    }
}
