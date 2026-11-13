package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * 26.3's LivingEntity.calculateFallDamage for falls the mod hurts by itself (a stalagmite's: causeFallDamage with its
 * own distance and multiplier). A mob that takes less (26.3's goat 10, frog 5) says how much; fall_damage_immune
 * ones take none. Their 1.7.10 fall takes the same off by itself.
 */
public interface FallDamage {

    /** How much less a fall hurts it. */
    int fallDamageReduction();

    /** calculateFallDamage: (the distance less 3) times the multiplier, rounded up, less the entity's reduction. */
    static int calculate(Entity e, float fallDistance, float damageModifier) {
        if (EntityTags.is(e, "fall_damage_immune")) {
            return 0;
        }
        int damage = MathHelper.ceiling_float_int((fallDistance - 3.0F) * damageModifier);
        return e instanceof FallDamage ? damage - ((FallDamage) e).fallDamageReduction() : damage;
    }
}
