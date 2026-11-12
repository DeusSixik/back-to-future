package com.futureold.entity;

import java.util.Random;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.futureold.FutureOld;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's Husk: a zombie (EntityModZombie) of the desert that does not burn by day, whose barehanded hits make the
 * target hungry (7 s per point of regional difficulty, floored) and that drowns into a zombie (1.7.10's, with the
 * conversion sound); a baby's eyes are at 0.825. Its sounds are its own, its texture 26.3's (adults drawn 1.0625 times
 * as large: client/RenderModZombie). It drops rotten flesh (0 to 2, looting adding), and killed by a player, by 2.5%
 * (looting I 3.5%, +1% a level) an iron ingot, a carrot or a potato (baked if it burned or the weapon has fire aspect).
 *
 * <p>
 * 26.3's camel husk (not in the mod) is left out: no husk spawns on one with a spear and a parched behind it (10% of
 * natural spawns), and none drops a rabbit's foot (only while riding one).
 */
public class EntityHusk extends EntityModZombie {

    private DamageSource deathSource;

    public EntityHusk(World world) {
        super(world);
    }

    /** 26.3's client tracking range: 8 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityHusk.class, "husk", 34, mod, 128, 3, true);
    }

    @Override
    protected float babyEyeHeight() {
        return 0.825F;
    }

    @Override
    protected EntityModZombie createSameKind() {
        return new EntityHusk(this.worldObj);
    }

    /** convertsToWhenDrowning: a zombie. */
    @Override
    protected EntityLiving createDrowned() {
        return new EntityZombie(this.worldObj);
    }

    /** Level event 1041: the husk's conversion sound (volume 2, pitch 0.8 to 1.2). */
    @Override
    protected void playConversionSound() {
        this.worldObj.playSoundEffect(
            this.posX,
            this.posY,
            this.posZ,
            FutureOld.MOD_ID + ":entity.husk.converted_to_zombie",
            2.0F,
            (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
    }

    /** doHurtTarget: a barehanded hit gives hunger for 140 ticks per point of regional difficulty. */
    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean result = super.attackEntityAsMob(target);
        if (result && getHeldItem() == null && target instanceof EntityLivingBase) {
            float difficulty = Monsters.effectiveDifficulty(this.worldObj, this.posX, this.posZ);
            ((EntityLivingBase) target).addPotionEffect(new PotionEffect(Potion.hunger.id, 140 * (int) difficulty));
        }
        return result;
    }

    /** finalizeSpawn: the zombie's, then its own roll for picking up items (not when converted). */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData groupData) {
        groupData = super.onSpawnWithEgg(groupData);
        float difficultyModifier = Monsters.specialMultiplier(this.worldObj, this.posX, this.posZ);
        if (this.spawnReason != SpawnReason.CONVERSION) {
            setCanPickUpLoot(this.rand.nextFloat() < 0.55F * difficultyModifier);
        }
        return groupData;
    }

    // ------------------------------------------------------------------ loot

    @Override
    public void onDeath(DamageSource source) {
        this.deathSource = source;
        super.onDeath(source);
    }

    /** loot_table/entities/husk. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        Random r = this.rand;
        int flesh = r.nextInt(3) + Math.round(looting * r.nextFloat());
        if (flesh > 0) {
            dropItem(Items.rotten_flesh, flesh);
        }
        float chance = looting > 0 ? 0.035F + 0.01F * (looting - 1) : 0.025F;
        if (recentlyHit && r.nextFloat() < chance) {
            int which = r.nextInt(3);
            Item item = which == 0 ? Items.iron_ingot : which == 1 ? Items.carrot : smeltsLoot() ? Items.baked_potato
                : Items.potato;
            entityDropItem(new ItemStack(item), 0.0F);
        }
    }

    /** furnace_smelt's condition: it is on fire, or the direct attacker's weapon has fire aspect (smelts_loot). */
    private boolean smeltsLoot() {
        if (isBurning()) {
            return true;
        }
        Entity direct = this.deathSource == null ? null : this.deathSource.getSourceOfDamage();
        return direct instanceof EntityLivingBase && EnchantmentHelper
            .getEnchantmentLevel(Enchantment.fireAspect.effectId, ((EntityLivingBase) direct).getHeldItem()) > 0;
    }

    /** The rare drop is the loot table's (dropFewItems). */
    @Override
    protected void dropRareDrop(int superRare) {}

    // ------------------------------------------------------------------ sounds

    @Override
    protected String getLivingSound() {
        return FutureOld.MOD_ID + ":entity.husk.ambient";
    }

    @Override
    protected String getHurtSound() {
        return FutureOld.MOD_ID + ":entity.husk.hurt";
    }

    @Override
    protected String getDeathSound() {
        return FutureOld.MOD_ID + ":entity.husk.death";
    }

    @Override
    protected String getStepSound() {
        return FutureOld.MOD_ID + ":entity.husk.step";
    }
}
