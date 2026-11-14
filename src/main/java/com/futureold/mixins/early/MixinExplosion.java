package com.futureold.mixins.early;

import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.world.Explosion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.SulfurCubes;

/**
 * ServerExplosion.hurtEntities' knockback times (1 - explosion_knockback_resistance) of the entity (an attribute of
 * 26.3 only the sulfur cube has in the mod: entity/SulfurCubes), after 1.7.10's blast protection.
 */
@Mixin(Explosion.class)
public abstract class MixinExplosion {

    @Redirect(
        method = "doExplosionA",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentProtection;func_92092_a(Lnet/minecraft/entity/Entity;D)D"))
    private double futureold$knockbackResistance(Entity entity, double knock) {
        return SulfurCubes.explosionKnockback(entity, EnchantmentProtection.func_92092_a(entity, knock));
    }
}
