package com.futureold.entity.ai.brain;

import java.util.Set;

import net.minecraft.entity.EntityCreature;
import net.minecraft.world.World;

/** 26.3's BehaviorControl: what a brain runs, with Behavior.Status. */
public interface BehaviorControl<E extends EntityCreature> {

    enum Status {
        STOPPED,
        RUNNING
    }

    Status getStatus();

    Set<Memory<?>> getRequiredMemories();

    boolean tryStart(World level, E body, long timestamp);

    void tickOrStop(World level, E body, long timestamp);

    void doStop(World level, E body, long timestamp);
}
