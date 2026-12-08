package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;

import com.futureold.entity.ai.MonsterGoals;

/**
 * 26.3's AbstractIllager over the mod's Raider: its arm pose (crossed by default; the client's model, client/
 * ModelIllager), no attacking baby villagers (canAttack), and the illager_friends for allies while neither has a team
 * (considersEntityAsAlly: they do not target each other). Not undead (1.7.10's EntityMob of the mod is). Its
 * RaiderOpenDoorGoal ({@link RaiderOpenDoor}) opens doors only in an active raid (26.3 gives it the vindicator only).
 */
public abstract class EntityModIllager extends EntityModRaider {

    /** 26.3's AbstractIllager.IllagerArmPose. */
    public enum ArmPose {
        CROSSED, ATTACKING, SPELLCASTING, BOW_AND_ARROW, CROSSBOW_HOLD, CROSSBOW_CHARGE, CELEBRATING, NEUTRAL
    }

    protected EntityModIllager(World world) {
        super(world);
    }

    public ArmPose getArmPose() {
        return ArmPose.CROSSED;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEFINED;
    }

    /** canAttack: not a baby villager (AbstractVillager: 1.7.10's villager). */
    @Override
    public boolean canAttackTarget(EntityLivingBase target) {
        return !(target instanceof EntityVillager && target.isChild());
    }

    /** considersEntityAsAlly: the illager_friends tag's, neither on a team (a team's own say is isOnSameTeam's). */
    @Override
    public boolean considersEntityAsAlly(Entity other) {
        return EntityTags.is(other, "illager_friends") && getTeam() == null
            && !(other instanceof EntityLivingBase && ((EntityLivingBase) other).getTeam() != null);
    }

    /**
     * AbstractIllager.RaiderOpenDoorGoal (OpenDoorGoal, the door not closed after): in an active raid, bumping into a
     * wooden door on its way, it opens it - and, as 26.3's OpenDoorGoal stops right after, shuts it the next time its
     * goals are looked at.
     */
    public static class RaiderOpenDoor extends MonsterGoals.DoorInteract {

        private final EntityModRaider raider;
        private final boolean closeDoor;
        private int forgetTime;

        public RaiderOpenDoor(EntityModRaider raider) {
            super(raider.ai);
            this.raider = raider;
            this.closeDoor = false;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && this.raider.hasActiveRaid();
        }

        @Override
        public boolean canContinueToUse() {
            return this.closeDoor && this.forgetTime > 0 && super.canContinueToUse();
        }

        @Override
        public void start() {
            this.forgetTime = 20;
            setOpen(true);
        }

        @Override
        public void stop() {
            setOpen(false);
        }

        @Override
        public void tick() {
            this.forgetTime--;
            super.tick();
        }

        private void setOpen(boolean open) {
            if (this.hasDoor) {
                Monsters.setDoorOpen(this.raider, this.raider.worldObj, this.doorX, this.doorY, this.doorZ, open);
            }
        }
    }
}
