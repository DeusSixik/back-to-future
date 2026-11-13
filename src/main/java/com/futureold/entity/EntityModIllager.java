package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;

/**
 * 26.3's AbstractIllager over the mod's Raider: its arm pose (crossed by default; the client's model, client/
 * ModelIllager), no attacking baby villagers (canAttack), and the illager_friends for allies while neither has a team
 * (considersEntityAsAlly: they do not target each other). Not undead (1.7.10's EntityMob of the mod is). Its
 * RaiderOpenDoorGoal needs a raid (see EntityModRaider) and is left out with them.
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
}
