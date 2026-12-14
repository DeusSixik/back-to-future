package com.futureold.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.futureold.FutureOld;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.4's freezing effect (FreezingMobEffect, PotionEffects26.FREEZING): its frost is powder snow's
 * (block/BlockPowderSnow: a tick more each tick, 1.5 a hurt fully frozen, leather armor and burning keep it out, the
 * shiver); immune_to_freezing (the undead, the snow golem, the polar bear) cannot have it (LivingEntity.canBeAffected:
 * MixinEntityLivingBase); its particle is 26.4's freezing, one of the mob's effects' particles (LivingEntity
 * .tickEffects: one in 4, 15 invisible, 5 times fewer ambient), and none of 1.7.10's swirls of its color
 * (MixinEntityLivingBase: the effects' color without it).
 * <p>
 * Not 26.3: touching fire (fire, soul fire, lava: World.func_147470_e, as 1.7.10's catching fire; a lit campfire:
 * BlockCampfire) takes the effect off at once; in 26.4 fire only keeps it from freezing.
 */
public final class Freezing {

    private Freezing() {}

    /** Under the freezing effect (on a client: its own player's, or a mob's sent by Levitation.sync). */
    public static boolean has(EntityLivingBase e) {
        return PotionEffects26.FREEZING != null && e.isPotionActive(PotionEffects26.FREEZING);
    }

    /**
     * immune_to_freezing (entity_tags.json, by 1.7.10's names): the zombie and skeleton horses of #undead share the
     * horse's name, so they go by their kind.
     */
    public static boolean immune(EntityLivingBase e) {
        return EntityTags.is(e, "immune_to_freezing") || e instanceof EntityHorse && ((EntityHorse) e).getHorseType() >= 3;
    }

    /** LivingEntity.canBeAffected: freezing on an immune_to_freezing mob. */
    public static boolean immuneTo(EntityLivingBase e, PotionEffect effect) {
        return PotionEffects26.FREEZING != null && effect.getPotionID() == PotionEffects26.FREEZING.id && immune(e);
    }

    /** Not 26.3: touching fire, the effect goes (on the server: the clients learn of it). */
    public static void touchedFire(EntityLivingBase e) {
        if (!e.worldObj.isRemote && has(e)) {
            e.removePotionEffect(PotionEffects26.FREEZING.id);
        }
    }

    public static final class Events {

        @SubscribeEvent
        public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
            EntityLivingBase e = event.entityLiving;
            if (!has(e)) {
                return;
            }
            if (!e.worldObj.isRemote) {
                if (e.worldObj.func_147470_e(e.boundingBox.contract(0.001D, 0.001D, 0.001D))) {
                    touchedFire(e);
                }
                return;
            }
            // LivingEntity.tickEffects: one of the effects' particles, freezing's one of them
            int bound = e.isInvisible() ? 15 : 4;
            int ambient = e.getDataWatcher()
                .getWatchableObjectByte(8) > 0 ? 5 : 1;
            int effects = Math.max(1, e.getActivePotionEffects()
                .size());
            if (e.getRNG()
                .nextInt(bound * ambient) == 0
                && e.getRNG()
                    .nextInt(effects) == 0) {
                FutureOld.proxy.freezingParticle(
                    e.worldObj,
                    e.posX + (2.0D * e.getRNG()
                        .nextDouble() - 1.0D) * e.width * 0.5D,
                    e.boundingBox.minY + e.height * e.getRNG()
                        .nextDouble(),
                    e.posZ + (2.0D * e.getRNG()
                        .nextDouble() - 1.0D) * e.width * 0.5D);
            }
        }
    }
}
