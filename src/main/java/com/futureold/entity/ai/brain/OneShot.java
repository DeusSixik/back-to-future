package com.futureold.entity.ai.brain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.EntityCreature;
import net.minecraft.world.World;

/**
 * 26.3's OneShot, as BehaviorBuilder makes them: its memories are as it needs (BehaviorBuilder's present, absent,
 * registered), then its trigger runs; true leaves it running till the brain's next tick of running ones, which stops
 * it.
 */
public abstract class OneShot<E extends EntityCreature> implements BehaviorControl<E> {

    /** The trigger of a OneShot (BehaviorBuilder's). */
    public interface Trigger<E extends EntityCreature> {

        boolean trigger(World level, E body, long timestamp);
    }

    private Status status = Status.STOPPED;
    private final Map<Memory<?>, Memory.Status> memories;

    protected OneShot(Map<Memory<?>, Memory.Status> memories) {
        this.memories = memories;
    }

    /** BehaviorBuilder.create of these memories and this trigger. */
    public static <E extends EntityCreature> OneShot<E> create(Map<Memory<?>, Memory.Status> memories,
        Trigger<? super E> trigger) {
        return new OneShot<E>(memories) {

            @Override
            protected boolean trigger(World level, E body, long timestamp) {
                return trigger.trigger(level, body, timestamp);
            }
        };
    }

    /** BehaviorBuilder.triggerIf: one with no memories, true when the test is. */
    public static <E extends EntityCreature> OneShot<E> triggerIf(java.util.function.Predicate<E> test) {
        return create(Collections.emptyMap(), (OneShot.Trigger<E>) (level, body, timestamp) -> test.test(body));
    }

    /**
     * BehaviorBuilder.triggerIf(predicate, behavior) (a sequence of the test and the behavior): the behavior's
     * memories, the test, then the behavior's trigger.
     */
    public static <E extends EntityCreature> OneShot<E> triggerIf(java.util.function.Predicate<E> test,
        OneShot<? super E> behavior) {
        return new OneShot<E>(behavior.memories) {

            @Override
            protected boolean trigger(World level, E body, long timestamp) {
                return test.test(body) && behavior.trigger(level, body, timestamp);
            }
        };
    }

    protected abstract boolean trigger(World level, E body, long timestamp);

    @Override
    public final Status getStatus() {
        return this.status;
    }

    @Override
    public Set<Memory<?>> getRequiredMemories() {
        return new LinkedHashSet<>(this.memories.keySet());
    }

    @Override
    public final boolean tryStart(World level, E body, long timestamp) {
        Brain<?> brain = Brain.of(body);
        for (Map.Entry<Memory<?>, Memory.Status> e : this.memories.entrySet()) {
            if (!brain.checkMemory(e.getKey(), e.getValue())) {
                return false;
            }
        }
        if (trigger(level, body, timestamp)) {
            this.status = Status.RUNNING;
            return true;
        }
        return false;
    }

    @Override
    public final void tickOrStop(World level, E body, long timestamp) {
        doStop(level, body, timestamp);
    }

    @Override
    public final void doStop(World level, E body, long timestamp) {
        this.status = Status.STOPPED;
    }
}
