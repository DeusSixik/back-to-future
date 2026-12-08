package com.futureold.entity;

import net.minecraft.entity.EntityLiving;

/**
 * 26.3's Raider as a raid sees it (entity/Raid): the mod's raiders (entity/EntityModRaider) and 1.7.10's witch
 * (MixinEntityWitch, entity/RaidWitch) - 26.3's witch is a raider too. Its raid, its wave, whether it may join one,
 * the ticks it spent outside the raid's village, whether it leads its wave, its noActionTime (1.7.10's entityAge) and
 * the raid's buffs.
 */
public interface Raider {

    /** The mob itself. */
    default EntityLiving raiderMob() {
        return (EntityLiving) this;
    }

    Raid getCurrentRaid();

    void setCurrentRaid(Raid raid);

    int getWave();

    void setWave(int wave);

    boolean canJoinRaid();

    void setCanJoinRaid(boolean canJoinRaid);

    int getTicksOutsideRaid();

    void setTicksOutsideRaid(int ticks);

    boolean isPatrolLeader();

    void setPatrolLeader(boolean leader);

    /** canBeLeader: whether it may lead a wave (wear the raid's banner). */
    boolean canBeLeader();

    /** Mob.getNoActionTime (1.7.10's entityAge). */
    int getNoActionTime();

    void setNoActionTime(int ticks);

    /** applyRaidBuffs: what the raid gives it when it joins a wave (server). */
    void applyRaidBuffs(int wave, boolean isCaptain);

    /** Raider.hasActiveRaid: in a raid that is active. */
    default boolean hasActiveRaid() {
        Raid raid = getCurrentRaid();
        return raid != null && raid.isActive();
    }
}
