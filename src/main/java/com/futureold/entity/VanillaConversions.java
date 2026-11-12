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
 * <li>a skeleton (not a wither skeleton) in powder snow 140 ticks ("FreezingTime") shakes 300
 * ("StrayConversionTime") and becomes a stray (event 1048); it does not freeze (Skeleton.canFreeze).</li>
 * </ul>
 * Each keeps its equipment, name and effects (ConversionParams.single: entity/Conversion). The times are kept in the
 * mob's Forge data, the shaking in its watcher (drawn by MixinRendererLivingEntity).
 */
public final class VanillaConversions {

    /** The shaking (ConversionTracker's data), on 1.7.10's zombie and skeleton. */
    private static final int DATA_CONVERTING = 26;
    private static final String AFFLICTION = FutureOld.MOD_ID + ":ConversionAffliction";
    private static final String CONVERSION = FutureOld.MOD_ID + ":ConversionTime";

    /** The kind that converts (the drowning zombie, the freezing skeleton), or null. */
    private enum Kind {
        DROWNING(600, 300), FREEZING(140, 300);

        final int afflictionTime, conversionTime;

        Kind(int afflictionTime, int conversionTime) {
            this.afflictionTime = afflictionTime;
            this.conversionTime = conversionTime;
        }
    }

    private static Kind kind(Entity e) {
        if (e instanceof EntityZombie && !(e instanceof EntityPigZombie) && !((EntityZombie) e).isVillager()) {
            return Kind.DROWNING;
        }
        if (e instanceof EntitySkeleton && ((EntitySkeleton) e).getSkeletonType() == 0) {
            return Kind.FREEZING;
        }
        return null;
    }

    /** Skeleton.canFreeze: false (it converts instead). */
    public static boolean cannotFreeze(Entity e) {
        return kind(e) == Kind.FREEZING;
    }

    /** isShaking, on both sides. */
    public static boolean isConverting(Entity e) {
        return (e instanceof EntityZombie || e instanceof EntitySkeleton) && kind(e) != null
            && e.getDataWatcher()
                .getWatchableObjectByte(DATA_CONVERTING) != 0;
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
        Kind kind = kind(e);
        if (kind == null || e.worldObj.isRemote || !e.isEntityAlive()) {
            return;
        }
        EntityLiving mob = (EntityLiving) e;
        NBTTagCompound data = e.getEntityData();
        boolean afflicted = kind == Kind.DROWNING ? e.isInsideOfMaterial(Material.water) : BlockPowderSnow.wasIn(e);
        boolean converting = isConverting(e);
        if (!converting && data.hasKey(CONVERSION) && data.getInteger(CONVERSION) >= 0) {
            // read from a save (readAdditionalSaveData: startConversion)
            setConverting(e, true);
            converting = true;
        }
        if (afflicted) {
            if (converting) {
                int time = data.getInteger(CONVERSION) - 1;
                data.setInteger(CONVERSION, time);
                if (time < 0) {
                    convert(mob, kind);
                }
            } else {
                int time = (data.hasKey(AFFLICTION) ? data.getInteger(AFFLICTION) : 0) + 1;
                data.setInteger(AFFLICTION, time);
                if (time >= kind.afflictionTime) {
                    data.setInteger(CONVERSION, kind.conversionTime);
                    setConverting(e, true);
                }
            }
        } else {
            data.setInteger(AFFLICTION, -1);
            data.setInteger(CONVERSION, -1);
            setConverting(e, false);
        }
    }

    private static void setConverting(Entity e, boolean converting) {
        e.getDataWatcher()
            .updateObject(DATA_CONVERTING, (byte) (converting ? 1 : 0));
    }

    /** ConversionTracker.doConversion: ConversionParams.single, then the post step and the level event's sound. */
    private static void convert(EntityLiving mob, Kind kind) {
        EntityLiving to = kind == Kind.DROWNING ? new EntityDrowned(mob.worldObj) : new EntityStray(mob.worldObj);
        Conversion.single(mob, to, true);
        if (kind == Kind.DROWNING) {
            EntityModZombie.handleAttributes(
                to,
                Monsters.specialMultiplier(to.worldObj, to.posX, to.posZ),
                EntityModZombie.SpawnReason.CONVERSION);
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
