package com.futureold.entity.ai.brain;

/** A mob of the 26.3 AI port run by a {@link Brain} (LivingEntity.getBrain). */
public interface BrainMob {

    Brain<?> getBrain();

    /** PathfinderMob.isPanicking of a brain's mob: it remembers it panics. */
    default boolean isPanicking() {
        return getBrain().hasMemoryValue(Memory.IS_PANICKING);
    }

    /** Animal.spawnChildFromBreeding (AnimalMakeLove's end): a baby of the two, as 1.7.10's breeding goal makes. */
    default void spawnChildFromBreeding(net.minecraft.entity.passive.EntityAnimal partner) {
        com.futureold.entity.ai.Goals.spawnChildFromBreeding((net.minecraft.entity.passive.EntityAnimal) this, partner);
    }
}
