package com.futureold.entity;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.content.Refs;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's CamelHusk: an undead camel (a monster of the monster cap, despawning until a player has used it), the camel's
 * size and attributes. It eats a rabbit's foot (camel_husk_food: heals, never in love), never breeds nor is a baby;
 * while a mob is first on it (a husk, then the parched behind it), that mob steers it and it neither panics nor takes a
 * lead; its spear charge goes 4 times as fast (chargeSpeedModifier). It drops 2 to 3 rotten flesh (0 to 1 more a level
 * of looting) and its saddle. Its sounds are its own (its steps at 0.4). It spawns only under a husk (EntityHusk: one in
 * 10 natural husks where it fits, with an iron spear, the parched behind).
 * <p>
 * 26.3's undead tags (zombies, undead, sensitive_to_smite, ignores_poison_and_regen, inverted_healing_and_harm,
 * wither_friends) are 1.7.10's undead creature attribute; can_breathe_under_water is its own. It is not of
 * dismounts_underwater (Forge's shouldDismountInWater).
 */
public class EntityCamelHusk extends EntityCamel {

    public EntityCamelHusk(World world) {
        super(world);
    }

    /** 26.3's client tracking range: 10 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityCamelHusk.class, "camel_husk", 45, mod, 160, 3, true);
    }

    /** removeWhenFarAway: always (persistent once a player used it: interact). */
    @Override
    protected boolean canDespawn() {
        return true;
    }

    /**
     * MobCategory.MONSTER: 1.7.10 counts by class, and an EntityAnimal would count as a creature. Persistent ones are
     * not counted (NaturalSpawner's).
     */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        if (forSpawnCount && isNoDespawnRequired()) {
            return false;
        }
        return type == EnumCreatureType.monster;
    }

    /** isMobControlled: a mob is first on it. */
    @Override
    public boolean isMobControlled() {
        return this.riddenByEntity instanceof EntityLiving;
    }

    /** interact: persistent once a player used it. */
    @Override
    public boolean interact(EntityPlayer player) {
        if (!this.worldObj.isRemote) {
            func_110163_bv();
        }
        return super.interact(player);
    }

    /** canBeLeashed: not while a mob steers it. */
    @Override
    public boolean allowLeashing() {
        return !isMobControlled() && super.allowLeashing();
    }

    /** isFood: camel_husk_food (the rabbit's foot). */
    @Override
    public boolean isFood(ItemStack stack) {
        return Refs.matchesAny(data().husk_food, stack);
    }

    @Override
    public boolean canMateWith(EntityAnimal partner) {
        return false;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        return null;
    }

    @Override
    protected boolean canFallInLove() {
        return false;
    }

    @Override
    protected boolean canBeABaby() {
        return false;
    }

    @Override
    public float chargeSpeedModifier() {
        return 4.0F;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    /** Not of dismounts_underwater. */
    @Override
    public boolean shouldDismountInWater(net.minecraft.entity.Entity rider) {
        return false;
    }

    // ------------------------------------------------------------------ sounds and loot

    @Override
    protected String getLivingSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.ambient";
    }

    @Override
    protected String getHurtSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.hurt";
    }

    @Override
    protected String getDeathSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.death";
    }

    @Override
    protected String getEatingSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.eat";
    }

    @Override
    protected String getDashingSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.dash";
    }

    @Override
    protected String getDashReadySound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.dash_ready";
    }

    @Override
    protected String getStandUpSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.stand";
    }

    @Override
    protected String getSitDownSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.sit";
    }

    @Override
    protected String getSaddleSound() {
        return FutureOld.MOD_ID + ":entity.camel_husk.saddle";
    }

    /** playStepSound: its own at 0.4. */
    @Override
    protected void playStep(boolean sand) {
        playSound(FutureOld.MOD_ID + (sand ? ":entity.camel_husk.step_sand" : ":entity.camel_husk.step"), 0.4F,
            1.0F);
    }

    /** The loot table: 2 to 3 rotten flesh, 0 to 1 more a level of looting. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        int n = 2 + this.rand.nextInt(2) + Math.round(looting * this.rand.nextFloat());
        entityDropItem(new ItemStack(Items.rotten_flesh, n), 0.0F);
    }
}
