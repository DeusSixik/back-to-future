package com.futureold.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.futureold.FutureOld;
import com.futureold.block.BlockPowderSnow;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's ConversionTrackers of 1.7.10's mobs (the mod's own have theirs):
 * <ul>
 * <li>a zombie (Zombie: not a zombie villager nor a zombified piglin) with its eyes under water 600 ticks
 * ("InWaterTime") shakes 300 ("DrownedConversionTime") and becomes a drowned (its sound, event 1040), its leader and
 * reinforcement attributes rolled (Zombie.handleAttributes by conversion); the mod's husk drowns into such a zombie;</li>
 * <li>26.4: such a zombie in powder snow without leather armor on (isWearingFreezeImmuneWearables) 140 ticks
 * ("FreezingTime") shakes 300 ("FrostbiteConversionTime") and becomes a frostbite (event 1056), its attributes rolled
 * as the drowned's; the mod's husk and drowned freeze into such a zombie (EntityModZombie);</li>
 * <li>a skeleton (not a wither skeleton) in powder snow 140 ticks ("FreezingTime") without leather armor on (26.4)
 * shakes 300 ("StrayConversionTime") and becomes a stray (event 1048); it does not freeze (Skeleton.canFreeze).</li>
 * </ul>
 * Each keeps its equipment, name and effects (ConversionParams.single: entity/Conversion). The times are kept in the
 * mob's Forge data, the shaking in its watcher (a bit a tracker; drawn by MixinRendererLivingEntity).
 */
public final class VanillaConversions {

    /** The shaking (ConversionTracker's data), on 1.7.10's zombie and skeleton. */
    private static final int DATA_CONVERTING = 26;
    private static final String AFFLICTION = FutureOld.MOD_ID + ":ConversionAffliction";
    private static final String CONVERSION = FutureOld.MOD_ID + ":ConversionTime";
    private static final String FREEZE_AFFLICTION = FutureOld.MOD_ID + ":FreezingTime";
    private static final String FREEZE_CONVERSION = FutureOld.MOD_ID + ":FrostbiteConversionTime";
    private static final Kind[] ZOMBIE = { Kind.DROWNING, Kind.ZOMBIE_FREEZING };
    private static final Kind[] SKELETON = { Kind.FREEZING };
    private static final Kind[] NONE = {};

    /** A tracker (the drowning zombie, the freezing zombie, the freezing skeleton): its times, its bit, its data. */
    private enum Kind {

        DROWNING(600, 300, 1, AFFLICTION, CONVERSION), FREEZING(140, 300, 1, AFFLICTION, CONVERSION),
        ZOMBIE_FREEZING(140, 300, 2, FREEZE_AFFLICTION, FREEZE_CONVERSION);

        final int afflictionTime, conversionTime, bit;
        final String afflictionKey, conversionKey;

        Kind(int afflictionTime, int conversionTime, int bit, String afflictionKey, String conversionKey) {
            this.afflictionTime = afflictionTime;
            this.conversionTime = conversionTime;
            this.bit = bit;
            this.afflictionKey = afflictionKey;
            this.conversionKey = conversionKey;
        }
    }

    private static Kind[] kinds(Entity e) {
        if (e instanceof EntityZombie && !(e instanceof EntityPigZombie) && !((EntityZombie) e).isVillager()) {
            return ZOMBIE;
        }
        if (e instanceof EntitySkeleton && ((EntitySkeleton) e).getSkeletonType() == 0) {
            return SKELETON;
        }
        return NONE;
    }

    /** Skeleton.canFreeze: false (it converts instead). */
    public static boolean cannotFreeze(Entity e) {
        return kinds(e) == SKELETON;
    }

    /** isShaking, on both sides. */
    public static boolean isConverting(Entity e) {
        return (e instanceof EntityZombie || e instanceof EntitySkeleton) && kinds(e).length > 0
            && e.getDataWatcher()
                .getWatchableObjectByte(DATA_CONVERTING) != 0;
    }

    private static boolean isConverting(Entity e, Kind kind) {
        return (e.getDataWatcher()
            .getWatchableObjectByte(DATA_CONVERTING) & kind.bit) != 0;
    }

    @SubscribeEvent
    public void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityZombie || event.entity instanceof EntitySkeleton) {
            event.entity.getDataWatcher()
                .addObject(DATA_CONVERTING, (byte) 0);
        }
    }

    /** ConversionTracker.tick, after powder snow's own (its "was in" is this tick's). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        Entity e = event.entityLiving;
        if (e.worldObj.isRemote) {
            return;
        }
        for (Kind kind : kinds(e)) {
            if (!e.isEntityAlive()) {
                return;
            }
            tick((EntityLiving) e, kind);
        }
    }

    private static void tick(EntityLiving mob, Kind kind) {
        NBTTagCompound data = mob.getEntityData();
        boolean afflicted = kind == Kind.DROWNING ? mob.isInsideOfMaterial(Material.water)
            : BlockPowderSnow.wasIn(mob) && !BlockPowderSnow.wearsFreezeImmune(mob);
        boolean converting = isConverting(mob, kind);
        if (!converting && data.hasKey(kind.conversionKey) && data.getInteger(kind.conversionKey) >= 0) {
            // read from a save (readAdditionalSaveData: startConversion)
            setConverting(mob, kind, true);
            converting = true;
        }
        if (afflicted) {
            if (converting) {
                int time = data.getInteger(kind.conversionKey) - 1;
                data.setInteger(kind.conversionKey, time);
                if (time < 0) {
                    convert(mob, kind);
                }
            } else {
                int time = (data.hasKey(kind.afflictionKey) ? data.getInteger(kind.afflictionKey) : 0) + 1;
                data.setInteger(kind.afflictionKey, time);
                if (time >= kind.afflictionTime) {
                    data.setInteger(kind.conversionKey, kind.conversionTime);
                    setConverting(mob, kind, true);
                }
            }
        } else {
            data.setInteger(kind.afflictionKey, -1);
            data.setInteger(kind.conversionKey, -1);
            setConverting(mob, kind, false);
        }
    }

    private static void setConverting(Entity e, Kind kind, boolean converting) {
        int b = e.getDataWatcher()
            .getWatchableObjectByte(DATA_CONVERTING);
        e.getDataWatcher()
            .updateObject(DATA_CONVERTING, (byte) (converting ? b | kind.bit : b & ~kind.bit));
    }

    /** ConversionTracker.doConversion: ConversionParams.single, then the post step and the level event's sound. */
    private static void convert(EntityLiving mob, Kind kind) {
        EntityLiving to = kind == Kind.DROWNING ? new EntityDrowned(mob.worldObj)
            : kind == Kind.ZOMBIE_FREEZING ? new EntityFrostbite(mob.worldObj) : new EntityStray(mob.worldObj);
        Conversion.single(mob, to, true);
        if (kind != Kind.FREEZING) {
            EntityModZombie.handleAttributes(
                to,
                Monsters.specialMultiplier(to.worldObj, to.posX, to.posZ),
                EntityModZombie.SpawnReason.CONVERSION);
        }
        if (kind == Kind.ZOMBIE_FREEZING) {
            // level event 1056: pitch 0.9 to 1
            EntityModZombie
                .playSoundAt(to, "entity.zombie.converted_to_frostbite", to.getRNG()
                    .nextFloat() * 0.1F + 0.9F);
            return;
        }
        String sound = kind == Kind.DROWNING ? "entity.zombie.converted_to_drowned" : "entity.skeleton.converted_to_stray";
        to.worldObj.playSoundEffect(
            to.posX,
            to.posY,
            to.posZ,
            FutureOld.MOD_ID + ":" + sound,
            2.0F,
            (to.getRNG()
                .nextFloat()
                - to.getRNG()
                    .nextFloat())
                * 0.2F + 1.0F);
    }
}
