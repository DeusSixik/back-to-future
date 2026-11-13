package com.futureold.entity;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.village.Village;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's villager panic (its brain's PANIC activity) for 1.7.10's villager, as a task of its AI in place of 1.7.10's
 * fleeing from zombies:
 * <ul>
 * <li>VillagerHostilesSensor (every 20 ticks): the nearest visible mob (within 16, in sight) of the hostiles within
 * their distance - a drowned, a husk, a vex, a zombie or zombie villager 8, a vindicator or a zoglin 10, an evoker or
 * a ravager 12, a pillager 15 (the illusioner, 12, is not in the mod);</li>
 * <li>HurtBySensor: hurt in the last 40 ticks (getLastDamageSource), and by whom;</li>
 * <li>VillagerPanicTrigger: either one sets it panicking, its walk dropped;</li>
 * <li>the panic package at 1.5 times its speed modifier of 0.5: within 6 of the hostile (or of who hurt it) it walks
 * away (LandRandomPos.getPosAway 16, 7: 1.7.10's findRandomTargetBlockAwayFrom), else it strolls 2 about
 * (VillageBoundRandomStroll: toward the village when out of it - 1.7.10's village within 32, not 26.3's sections);</li>
 * <li>VillagerCalmDown: no hostile, not hurt lately and who hurt it farther than 6, it calms down.</li>
 * </ul>
 */
public class VillagerPanic extends EntityAIBase {

    private static final double SAFE_DISTANCE_FROM_DANGER = 36.0D;
    private static final double RUNAWAY_SPEED = 0.5D * 1.5D;

    /** The last hurt of each villager: its time and who did it (HurtBySensor's memories). */
    private static final Map<EntityVillager, Object[]> HURT = new WeakHashMap<>();

    private final EntityVillager villager;
    private EntityLivingBase nearestHostile;
    private long nextScan;

    public VillagerPanic(EntityVillager villager) {
        this.villager = villager;
        this.nextScan = villager.worldObj.getTotalWorldTime() + villager.getRNG()
            .nextInt(20);
        setMutexBits(1);
    }

    /** VillagerHostilesSensor's distance of a hostile, or 0 for none. */
    private static float hostileDistance(EntityLivingBase e) {
        if (e instanceof EntityPillager) {
            return 15.0F;
        }
        if (e instanceof EntityEvoker || e instanceof EntityRavager) {
            return 12.0F;
        }
        if (e instanceof EntityZoglin || e instanceof EntityVindicator) {
            return 10.0F;
        }
        if (e instanceof EntityVex || e instanceof EntityDrowned || e instanceof EntityHusk
            || e instanceof EntityZombie && !(e instanceof EntityPigZombie)) {
            return 8.0F;
        }
        return 0.0F;
    }

    /** The sensors' memories (NEAREST_HOSTILE every 20 ticks). */
    @SuppressWarnings("unchecked")
    private void sense() {
        long now = this.villager.worldObj.getTotalWorldTime();
        if (now < this.nextScan && (this.nearestHostile == null || this.nearestHostile.isEntityAlive())) {
            return;
        }
        this.nextScan = now + 20;
        this.nearestHostile = null;
        double best = Double.MAX_VALUE;
        AxisAlignedBB box = this.villager.boundingBox.expand(16.0D, 16.0D, 16.0D);
        for (EntityLivingBase e : (List<EntityLivingBase>) this.villager.worldObj
            .getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            float d = hostileDistance(e);
            double dist = e.getDistanceSqToEntity(this.villager);
            if (d > 0.0F && e.isEntityAlive()
                && dist <= 256.0D
                && dist <= d * d
                && dist < best
                && this.villager.getEntitySenses()
                    .canSee(e)) {
                best = dist;
                this.nearestHostile = e;
            }
        }
    }

    private Object[] hurt() {
        return HURT.get(this.villager);
    }

    /** HURT_BY: hurt in the last 40 ticks. */
    private boolean hurtLately() {
        Object[] h = hurt();
        return h != null && this.villager.worldObj.getTotalWorldTime() - (Long) h[0] <= 40L;
    }

    /** HURT_BY_ENTITY: who hurt it, while alive. */
    private EntityLivingBase hurtByEntity() {
        Object[] h = hurt();
        EntityLivingBase e = h == null ? null : (EntityLivingBase) h[1];
        return e != null && e.isEntityAlive() && e.worldObj == this.villager.worldObj ? e : null;
    }

    /** VillagerCalmDown's feelScared; calm, it forgets the hurt. */
    private boolean scared() {
        EntityLivingBase by = hurtByEntity();
        boolean scared = hurtLately() || this.nearestHostile != null
            || by != null && by.getDistanceSqToEntity(this.villager) <= SAFE_DISTANCE_FROM_DANGER;
        if (!scared) {
            HURT.remove(this.villager);
        }
        return scared;
    }

    /** VillagerPanicTrigger: hurt (HURT_BY) or a hostile near. */
    @Override
    public boolean shouldExecute() {
        sense();
        return hurtLately() || this.nearestHostile != null;
    }

    @Override
    public boolean continueExecuting() {
        sense();
        return scared();
    }

    /** Panicking drops its walk (PATH, WALK_TARGET). */
    @Override
    public void startExecuting() {
        this.villager.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void resetTask() {
        this.villager.getNavigator()
            .clearPathEntity();
    }

    /** The panic package: with no walk, away from danger within 6, else a stroll. */
    @Override
    public void updateTask() {
        if (!this.villager.getNavigator()
            .noPath()) {
            return;
        }
        if (fleeFrom(this.nearestHostile) || fleeFrom(hurtByEntity())) {
            return;
        }
        stroll();
    }

    /** SetWalkTargetAwayFrom (desired distance 6): a place away within 16 and 7, ten tries. */
    private boolean fleeFrom(EntityLivingBase danger) {
        if (danger == null || danger.getDistanceSqToEntity(this.villager) >= 36.0D) {
            return false;
        }
        Vec3 from = Vec3.createVectorHelper(danger.posX, danger.posY, danger.posZ);
        for (int i = 0; i < 10; i++) {
            Vec3 to = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this.villager, 16, 7, from);
            if (to != null) {
                this.villager.getNavigator()
                    .tryMoveToXYZ(to.xCoord, to.yCoord, to.zCoord, RUNAWAY_SPEED);
                break;
            }
        }
        return true;
    }

    /** VillageBoundRandomStroll(2, 2): about it in a village, else toward the village near. */
    private void stroll() {
        int x = MathHelper.floor_double(this.villager.posX);
        int y = MathHelper.floor_double(this.villager.posY);
        int z = MathHelper.floor_double(this.villager.posZ);
        Vec3 to;
        if (Omens.isVillage(this.villager.worldObj, x, y, z) || this.villager.worldObj.villageCollectionObj == null) {
            to = RandomPositionGenerator.findRandomTarget(this.villager, 2, 2);
        } else {
            Village near = this.villager.worldObj.villageCollectionObj.findNearestVillage(x, y, z, 32);
            if (near != null) {
                ChunkCoordinates c = near.getCenter();
                to = RandomPositionGenerator.findRandomTargetBlockTowards(
                    this.villager,
                    2,
                    2,
                    Vec3.createVectorHelper(c.posX + 0.5D, c.posY, c.posZ + 0.5D));
            } else {
                to = RandomPositionGenerator.findRandomTarget(this.villager, 2, 2);
            }
        }
        if (to != null) {
            this.villager.getNavigator()
                .tryMoveToXYZ(to.xCoord, to.yCoord, to.zCoord, RUNAWAY_SPEED);
        }
    }

    /**
     * The villager's panic in place of 1.7.10's fleeing from zombies (EntityAIAvoidEntity), its hiding at a bell
     * (entity/VillagerHide), and its hurts for its sensors.
     */
    public static final class Events {

        @SubscribeEvent
        public void onJoin(EntityJoinWorldEvent event) {
            if (!(event.entity instanceof EntityVillager) || event.world.isRemote) {
                return;
            }
            EntityVillager v = (EntityVillager) event.entity;
            boolean has = false;
            for (Object o : v.tasks.taskEntries.toArray()) {
                EntityAIBase task = ((EntityAITasks.EntityAITaskEntry) o).action;
                if (task instanceof EntityAIAvoidEntity) {
                    v.tasks.removeTask(task);
                } else if (task instanceof VillagerPanic) {
                    has = true;
                }
            }
            if (!has) {
                // ReactToBell after VillagerPanicTrigger: hiding at a bell comes before panic
                v.tasks.addTask(0, new VillagerHide(v));
                v.tasks.addTask(1, new VillagerPanic(v));
            }
        }

        @SubscribeEvent
        public void onHurt(LivingHurtEvent event) {
            if (event.entityLiving instanceof EntityVillager && !event.entityLiving.worldObj.isRemote) {
                EntityLivingBase by = event.source.getEntity() instanceof EntityLivingBase
                    ? (EntityLivingBase) event.source.getEntity()
                    : null;
                Object[] old = HURT.get(event.entityLiving);
                if (by == null && old != null) {
                    by = (EntityLivingBase) old[1];
                }
                HURT.put(
                    (EntityVillager) event.entityLiving,
                    new Object[] { event.entityLiving.worldObj.getTotalWorldTime(), by });
            }
        }
    }
}
