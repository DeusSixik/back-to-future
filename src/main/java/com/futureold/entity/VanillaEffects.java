package com.futureold.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.futureold.mixins.early.AccessorPotion;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's MobEffects where 1.7.10's effects differ (Strength, Weakness and the attack speed of Haste and Mining
 * Fatigue are Modern Poses' combat.potions):
 * <ul>
 * <li>their colors ({@link #colors}: particles, potions, tipped arrows), of most of them other in 26.3;</li>
 * <li>Hunger: 0.005 exhaustion a tick a level (MixinPotion);</li>
 * <li>Absorption (AbsorptionMobEffect, its max_absorption 4 a level): added, the absorption is raised to it, not added
 * to; removed, what is left over it goes; the effect ends once the absorption is gone ({@link Events})
 * (MixinPotionAbsorption);</li>
 * <li>a wither skeleton takes no Wither (WitherSkeleton.canBeAffected: MixinEntityLivingBase);</li>
 * <li>in lava with Fire Resistance the fog ends 5 blocks away (client/LavaFog).</li>
 * </ul>
 * The others are 1.7.10's as 26.3's: the speeds, Jump Boost, Nausea, Regeneration, Resistance, Fire Resistance, Water
 * Breathing, Invisibility, Blindness, Night Vision, Poison, Wither, Health Boost, Saturation, Instant Health and
 * Damage. The potions' durations: item/ModPotions.durations.
 */
public final class VanillaEffects {

    private VanillaEffects() {}

    /** MobEffects' colors of 1.7.10's effects (those 26.3 keeps are the same). */
    public static void colors() {
        color(Potion.moveSpeed, 3402751);
        color(Potion.moveSlowdown, 9154528);
        color(Potion.damageBoost, 16762624);
        color(Potion.harm, 11101546);
        color(Potion.jump, 16646020);
        color(Potion.resistance, 9520880);
        color(Potion.fireResistance, 16750848);
        color(Potion.waterBreathing, 10017472);
        color(Potion.invisibility, 16185078);
        color(Potion.nightVision, 12779366);
        color(Potion.poison, 8889187);
        color(Potion.wither, 7561558);
    }

    private static void color(Potion p, int color) {
        ((AccessorPotion) p).futureold$setLiquidColor(color);
    }

    /** AbsorptionMobEffect.onEffectStarted: the absorption at least 4 a level (max_absorption). */
    public static void absorptionAdded(EntityLivingBase e, float max) {
        e.setAbsorptionAmount(Math.max(e.getAbsorptionAmount(), max));
    }

    /** max_absorption gone with the effect: no absorption is left over it. */
    public static void absorptionRemoved(EntityLivingBase e) {
        e.setAbsorptionAmount(0.0F);
    }

    /** WitherSkeleton.canBeAffected. */
    public static boolean immune(EntityLivingBase e, PotionEffect effect) {
        return effect.getPotionID() == Potion.wither.id && e instanceof EntitySkeleton
            && ((EntitySkeleton) e).getSkeletonType() == 1;
    }

    /** AbsorptionMobEffect.applyEffectTick: once the absorption is gone, the effect ends (on the server). */
    public static final class Events {

        @SubscribeEvent
        public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
            EntityLivingBase e = event.entityLiving;
            if (!e.worldObj.isRemote && e.getAbsorptionAmount() <= 0.0F
                && e.isPotionActive(Potion.field_76444_x)) {
                e.removePotionEffect(Potion.field_76444_x.id);
            }
        }
    }
}
