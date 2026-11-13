package com.futureold.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import com.futureold.block.OminousBanner;
import com.futureold.entity.ai.Goal;
import com.futureold.entity.ai.Goals;
import com.futureold.entity.ai.PathNavigation;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * 26.3's PatrollingMonster and Raider (one class here: only raiders patrol) over the mod's Monster: a patrol leader
 * leads its patrol ("PatrolLeader", "Patrolling", "patrol_target") far across the land
 * ({@link LongDistancePatrol}), wears the ominous banner (6% of spawns but a patrol's, an event's or a structure's;
 * always dropped) and with it is a captain; patrolling, it despawns only beyond 128 blocks (removeWhenFarAway); it
 * spawns at a block light of 8 or less, at any sky light (checkPatrollingMonsterSpawnRules); as a Raider its
 * noActionTime goes 2 a tick (updateNoActionTime), and it may join raids ("CanJoinRaid", "Wave").
 * <p>
 * Raids (Raid, Raids) are not in the mod yet: a raider is never in one ({@link #hasActiveRaid}), so Raider's goals,
 * which all need a raid (ObtainRaidLeaderBannerGoal, PathfindToRaidGoal, RaiderMoveThroughVillageGoal,
 * RaiderCelebration), and its raid hooks (joining a raid near it, leaving it on death, the boss bar, the raid's
 * banner) are left out until they are; the celebrating flag is kept for them. Patrols come from 26.3's PatrolSpawner,
 * natural spawning that another mod does: {@link #spawnPatrolMember} is its spawning of one member.
 */
public abstract class EntityModRaider extends EntityModMonster {

    private static final int DATA_CELEBRATING = 20;

    /** The EntitySpawnReason of the next onSpawnWithEgg (the patrol's, an event's and a structure's matter here). */
    public enum SpawnReason {
        OTHER, PATROL, EVENT, STRUCTURE
    }

    protected SpawnReason spawnReason = SpawnReason.OTHER;
    private int[] patrolTarget;
    private boolean patrolLeader;
    private boolean patrolling;
    private int wave;
    private boolean canJoinRaid;

    protected EntityModRaider(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_CELEBRATING, (byte) 0);
    }

    /** PatrollingMonster.registerGoals (Raider's need raids: see the class). */
    protected void registerRaiderGoals() {
        this.ai.goalSelector.addGoal(4, new LongDistancePatrol(this, 0.7D, 0.595D));
    }

    // ------------------------------------------------------------------ raids

    /** Raider.hasActiveRaid: raids are not in the mod yet, so never. */
    public boolean hasActiveRaid() {
        return false;
    }

    /** Raider.getCurrentRaid() == null: always (no raids yet). */
    public boolean hasNoRaid() {
        return true;
    }

    public boolean canJoinRaid() {
        return this.canJoinRaid;
    }

    public void setCanJoinRaid(boolean canJoinRaid) {
        this.canJoinRaid = canJoinRaid;
    }

    public int getWave() {
        return this.wave;
    }

    public boolean isCelebrating() {
        return this.dataWatcher.getWatchableObjectByte(DATA_CELEBRATING) != 0;
    }

    public void setCelebrating(boolean celebrating) {
        this.dataWatcher.updateObject(DATA_CELEBRATING, (byte) (celebrating ? 1 : 0));
    }

    /** Raider.getCelebrateSound. */
    public abstract String getCelebrateSound();

    /** Raider.isCaptain: the ominous banner on its head, and a patrol leader. */
    public boolean isCaptain() {
        return OminousBanner.matches(getEquipmentInSlot(4)) && isPatrolLeader();
    }

    // ------------------------------------------------------------------ patrols

    public boolean canBeLeader() {
        return true;
    }

    /** Raider.canJoinPatrol: not in an active raid. */
    public boolean canJoinPatrol() {
        return !hasActiveRaid();
    }

    public void setPatrolTarget(int x, int y, int z) {
        this.patrolTarget = new int[] { x, y, z };
        this.patrolling = true;
    }

    public int[] getPatrolTarget() {
        return this.patrolTarget;
    }

    public boolean hasPatrolTarget() {
        return this.patrolTarget != null;
    }

    public void setPatrolLeader(boolean isLeader) {
        this.patrolLeader = isLeader;
        this.patrolling = true;
    }

    public boolean isPatrolLeader() {
        return this.patrolLeader;
    }

    /** findPatrolTarget: up to 500 blocks off sideways, at its height. */
    public void findPatrolTarget() {
        this.patrolTarget = new int[] { MathHelper.floor_double(this.posX) - 500 + this.rand.nextInt(1000),
            MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ) - 500 + this.rand.nextInt(1000) };
        this.patrolling = true;
    }

    protected boolean isPatrolling() {
        return this.patrolling;
    }

    protected void setPatrolling(boolean value) {
        this.patrolling = value;
    }

    /**
     * PatrolSpawner.spawnPatrolMember at a place (the caller's: the column's top): where its spawn rules allow, a new
     * member of the patrol - a leader leads it to a target of its own - spawned for the patrol. False if none could.
     */
    public static boolean spawnPatrolMember(EntityModRaider mob, World world, int x, int y, int z, boolean isLeader) {
        if (!PhantomSpawner.isValidEmptySpawnBlock(world, x, y, z)) {
            return false;
        }
        mob.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
        if (!mob.patrollingSpawnRules()) {
            return false;
        }
        if (isLeader) {
            mob.setPatrolLeader(true);
            mob.findPatrolTarget();
        }
        mob.spawnReason = SpawnReason.PATROL;
        mob.onSpawnWithEgg(null);
        world.spawnEntityInWorld(mob);
        return true;
    }

    // ------------------------------------------------------------------ spawning

    /**
     * finalizeSpawn of PatrollingMonster and Raider: 6% of spawns but a patrol's, an event's or a structure's make a
     * patrol leader, which wears the ominous banner (dropped whole); a patrol's member patrols; it may join raids (all
     * but a natural witch); then Mob's follow range bonus.
     */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData groupData) {
        SpawnReason reason = this.spawnReason;
        this.spawnReason = SpawnReason.OTHER;
        if (reason != SpawnReason.PATROL && reason != SpawnReason.EVENT
            && reason != SpawnReason.STRUCTURE
            && this.worldObj.rand.nextFloat() < 0.06F
            && canBeLeader()) {
            this.patrolLeader = true;
        }
        if (isPatrolLeader()) {
            setCurrentItemOrArmor(4, OminousBanner.create());
            setEquipmentDropChance(4, 2.0F);
        }
        if (reason == SpawnReason.PATROL) {
            this.patrolling = true;
        }
        setCanJoinRaid(true);
        Monsters.followRangeBonus(this);
        return groupData;
    }

    /**
     * checkPatrollingMonsterSpawnRules: not at a block light above 8, else checkAnyLightMonsterSpawnRules (not in
     * peaceful, a block below to spawn on, nothing in the way).
     */
    @Override
    public boolean getCanSpawnHere() {
        return patrollingSpawnRules();
    }

    private boolean patrollingSpawnRules() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        if (this.worldObj.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > 8) {
            return false;
        }
        return Monsters.anyLightMonsterSpawnRules(this);
    }

    /** Not a surface monster (checkPatrollingMonsterSpawnRules asks for no sky). */
    @Override
    protected boolean needsSkyToSpawn() {
        return false;
    }

    // ------------------------------------------------------------------ ticks

    /**
     * Monster.aiStep's updateNoActionTime is Raider's: 2 more a tick whatever the light (1.7.10's EntityMob adds its 2
     * only in the light).
     */
    @Override
    public void onLivingUpdate() {
        boolean bright = getBrightness(1.0F) > 0.5F;
        super.onLivingUpdate();
        if (!bright) {
            this.entityAge += 2;
        }
    }

    /**
     * Mob.checkDespawn with PatrollingMonster.removeWhenFarAway: patrolling, it is removed only beyond 128 blocks of
     * every player (not now and then beyond 32); else 1.7.10's despawning.
     */
    @Override
    protected void despawnEntity() {
        if (!this.patrolling) {
            super.despawnEntity();
            return;
        }
        if (isNoDespawnRequired()) {
            this.entityAge = 0;
            return;
        }
        if ((this.entityAge & 0x1F) == 0x1F) {
            Event.Result result = ForgeEventFactory.canEntityDespawn(this);
            if (result != Event.Result.DEFAULT) {
                if (result == Event.Result.DENY) {
                    this.entityAge = 0;
                } else {
                    setDead();
                }
                return;
            }
        }
        EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, -1.0D);
        if (player != null) {
            double d = player.getDistanceSqToEntity(this);
            if (canDespawn() && d > 16384.0D) {
                setDead();
            } else if (d < 1024.0D) {
                this.entityAge = 0;
            }
        }
    }

    // ------------------------------------------------------------------ saving

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.patrolTarget != null) {
            tag.setIntArray("patrol_target", this.patrolTarget.clone());
        }
        tag.setBoolean("PatrolLeader", this.patrolLeader);
        tag.setBoolean("Patrolling", this.patrolling);
        tag.setInteger("Wave", this.wave);
        tag.setBoolean("CanJoinRaid", this.canJoinRaid);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        int[] target = tag.getIntArray("patrol_target");
        this.patrolTarget = target.length == 3 ? target.clone() : null;
        this.patrolLeader = tag.getBoolean("PatrolLeader");
        this.patrolling = tag.getBoolean("Patrolling");
        this.wave = tag.getInteger("Wave");
        this.canJoinRaid = tag.getBoolean("CanJoinRaid");
    }

    // ------------------------------------------------------------------ goals

    /**
     * PatrollingMonster.LongDistancePatrolGoal: patrolling with a target, no target to fight and no rider steering
     * it, when its path is done: alone, it stops patrolling; a leader near its target (10 blocks) picks a new one;
     * else it walks 10 blocks on toward a point beside the target (the way to it turned by yRot(90) - radians, as
     * 26.3 has it - and 0.4 of it), on the column's top without leaves, a leader setting it for its companions (the
     * raiders within 16 that may join a patrol); with no path there, it walks somewhere within 8 and waits 10 s.
     */
    public static class LongDistancePatrol extends Goal {

        private static final int NAVIGATION_FAILED_COOLDOWN = 200;
        private final EntityModRaider mob;
        private final double speedModifier;
        private final double leaderSpeedModifier;
        private long cooldownUntil = -1L;

        public LongDistancePatrol(EntityModRaider mob, double speedModifier, double leaderSpeedModifier) {
            this.mob = mob;
            this.speedModifier = speedModifier;
            this.leaderSpeedModifier = leaderSpeedModifier;
            setFlags(MOVE);
        }

        @Override
        public boolean canUse() {
            boolean isOnCooldown = this.mob.worldObj.getTotalWorldTime() < this.cooldownUntil;
            return this.mob.isPatrolling() && this.mob.ai.getTarget() == null
                && this.mob.getControllingPassenger() == null
                && this.mob.hasPatrolTarget()
                && !isOnCooldown;
        }

        @Override
        public void tick() {
            boolean patrolLeader = this.mob.isPatrolLeader();
            PathNavigation navigation = this.mob.ai.navigation;
            if (!navigation.isDone()) {
                return;
            }
            List<EntityModRaider> companions = findPatrolCompanions();
            int[] t = this.mob.getPatrolTarget();
            if (this.mob.isPatrolling() && companions.isEmpty()) {
                this.mob.setPatrolling(false);
            } else if (patrolLeader && closerToCenterThan(t, this.mob, 10.0D)) {
                this.mob.findPatrolTarget();
            } else {
                // Vec3.atBottomCenterOf(target); the way from it to the mob, turned and shortened, from it
                double tx = t[0] + 0.5D, ty = t[1], tz = t[2] + 0.5D;
                double dx = this.mob.posX - tx, dy = this.mob.posY - ty, dz = this.mob.posZ - tz;
                // Vec3.yRot(90.0F): radians
                double cos = Math.cos(90.0F), sin = Math.sin(90.0F);
                double rx = dx * cos + dz * sin, rz = dz * cos - dx * sin;
                double lx = rx * 0.4D + tx, ly = dy * 0.4D + ty, lz = rz * 0.4D + tz;
                // 10 blocks from the mob toward it
                double mx = lx - this.mob.posX, my = ly - this.mob.posY, mz = lz - this.mob.posZ;
                double len = Math.sqrt(mx * mx + my * my + mz * mz);
                if (len < 1.0E-5D) {
                    mx = my = mz = 0.0D;
                } else {
                    mx /= len;
                    my /= len;
                    mz /= len;
                }
                int px = MathHelper.floor_double(mx * 10.0D + this.mob.posX);
                int pz = MathHelper.floor_double(mz * 10.0D + this.mob.posZ);
                int py = Goals.motionBlockingNoLeavesHeight(this.mob.worldObj, px, pz);
                if (!navigation.moveTo(px, py, pz, patrolLeader ? this.leaderSpeedModifier : this.speedModifier)) {
                    moveRandomly();
                    this.cooldownUntil = this.mob.worldObj.getTotalWorldTime() + NAVIGATION_FAILED_COOLDOWN;
                } else if (patrolLeader) {
                    for (EntityModRaider companion : companions) {
                        companion.setPatrolTarget(px, py, pz);
                    }
                }
            }
        }

        /** BlockPos.closerToCenterThan: the block's middle nearer than the distance. */
        private static boolean closerToCenterThan(int[] t, EntityModRaider m, double dist) {
            double dx = t[0] + 0.5D - m.posX, dy = t[1] + 0.5D - m.posY, dz = t[2] + 0.5D - m.posZ;
            return dx * dx + dy * dy + dz * dz < dist * dist;
        }

        @SuppressWarnings("unchecked")
        private List<EntityModRaider> findPatrolCompanions() {
            List<EntityModRaider> out = new ArrayList<>();
            AxisAlignedBB box = this.mob.boundingBox.expand(16.0D, 16.0D, 16.0D);
            for (EntityModRaider r : (List<EntityModRaider>) this.mob.worldObj
                .getEntitiesWithinAABB(EntityModRaider.class, box)) {
                if (r != this.mob && r.canJoinPatrol()) {
                    out.add(r);
                }
            }
            return out;
        }

        private boolean moveRandomly() {
            java.util.Random random = this.mob.getRNG();
            int x = MathHelper.floor_double(this.mob.posX) - 8 + random.nextInt(16);
            int z = MathHelper.floor_double(this.mob.posZ) - 8 + random.nextInt(16);
            int y = Goals.motionBlockingNoLeavesHeight(this.mob.worldObj, x, z);
            return this.mob.ai.navigation.moveTo(x, y, z, this.speedModifier);
        }
    }

    /**
     * Raider.HoldGroundAttackGoal: out of a raid, patrolling, with a target, not yet aggressive and not hurt by a
     * player, it stops and tells the raiders within 8 of the target; it watches the target (a sound one time in 50)
     * until it comes within the radius, then turns aggressive; ending, it sets them all on it, aggressive.
     */
    public static class HoldGroundAttack extends Goal {

        private final EntityModRaider mob;
        private final float hostileRadiusSqr;

        public HoldGroundAttack(EntityModRaider mob, float hostileRadius) {
            this.mob = mob;
            this.hostileRadiusSqr = hostileRadius * hostileRadius;
            setFlags(MOVE | LOOK);
        }

        @Override
        public boolean canUse() {
            EntityLivingBase lastHurtByMob = this.mob.getAITarget();
            return this.mob.hasNoRaid() && this.mob.isPatrolling()
                && this.mob.ai.getTarget() != null
                && !this.mob.isAggressive()
                && !(lastHurtByMob instanceof EntityPlayer);
        }

        @Override
        public void start() {
            this.mob.ai.navigation.stop();
            for (EntityModRaider entity : nearbyRaiders()) {
                entity.ai.setTarget(this.mob.ai.getTarget());
            }
        }

        @Override
        public void stop() {
            EntityLivingBase target = this.mob.ai.getTarget();
            if (target != null) {
                for (EntityModRaider entity : nearbyRaiders()) {
                    entity.ai.setTarget(target);
                    entity.setAggressive(true);
                }
                this.mob.setAggressive(true);
            }
        }

        /** shoutTargeting (non-combat, 8 blocks, unseen, invisibility untested) within the box grown by 8. */
        @SuppressWarnings("unchecked")
        private List<EntityModRaider> nearbyRaiders() {
            List<EntityModRaider> out = new ArrayList<>();
            AxisAlignedBB box = this.mob.boundingBox.expand(8.0D, 8.0D, 8.0D);
            for (EntityModRaider r : (List<EntityModRaider>) this.mob.worldObj
                .getEntitiesWithinAABB(EntityModRaider.class, box)) {
                if (Goals.test(this.mob.ai, r, false, 8.0D, false, false, null)) {
                    out.add(r);
                }
            }
            return out;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            EntityLivingBase target = this.mob.ai.getTarget();
            if (target == null) {
                return;
            }
            if (this.mob.getDistanceSqToEntity(target) > this.hostileRadiusSqr) {
                this.mob.ai.lookControl.setLookAt(target, 30.0F, 30.0F);
                if (this.mob.getRNG()
                    .nextInt(50) == 0) {
                    this.mob.playLivingSound();
                }
            } else {
                this.mob.setAggressive(true);
            }
        }
    }

}
