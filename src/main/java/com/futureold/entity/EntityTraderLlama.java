package com.futureold.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.futureold.entity.ai.Goals;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's TraderLlama: a llama in the wandering trader's decor (unless it wears a carpet) that panics at 2, spits at
 * zombies (not zombified piglins), and is gone after 47999 ticks ("DespawnDelay") unless it is tamed, leashed, ridden
 * by a player, age locked or persistent; its babies are trader llamas that stay. Its finalizeSpawn's group data
 * without babies is replaced by Llama's (one in 20 a baby after the first), so a group of them is as llamas'.
 * <p>
 * 1.7.10 has no wandering trader nor illagers: what 26.3's trader llama does for its trader (keeping its despawn
 * time, not letting a player on while leashed to it, defending it) and its spitting at illagers never come about; it
 * comes only from its spawn egg.
 */
public class EntityTraderLlama extends EntityLlama {

    private static final int DEFAULT_DESPAWN_DELAY = 47999;

    private int despawnDelay = DEFAULT_DESPAWN_DELAY;
    private final Goals.Panic traderPanic;

    public EntityTraderLlama(World world) {
        super(world);
        // registerGoals: Llama's, then these
        this.traderPanic = new Goals.Panic(this.ai, 2.0D);
        this.ai.goalSelector.addGoal(1, this.traderPanic);
        this.ai.targetSelector.addGoal(
            2,
            new Goals.NearestAttackableTarget(
                this.ai,
                EntityZombie.class,
                10,
                true,
                (EntityLivingBase e) -> !(e instanceof EntityPigZombie)));
    }

    /** 26.3's client tracking range: 10 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityTraderLlama.class, "trader_llama", 26, mod, 160, 3, true);
    }

    @Override
    public boolean isTraderLlama() {
        return true;
    }

    /** makeNewLlama: a trader llama that stays. */
    @Override
    protected EntityLlama makeNewLlama() {
        EntityTraderLlama baby = new EntityTraderLlama(this.worldObj);
        baby.func_110163_bv();
        return baby;
    }

    public void setDespawnDelay(int despawnDelay) {
        this.despawnDelay = despawnDelay;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            maybeDespawn();
        }
    }

    private void maybeDespawn() {
        if (canDespawnNow()) {
            this.despawnDelay--;
            if (this.despawnDelay <= 0) {
                clearLeashed(true, false);
                setDead();
            }
        }
    }

    private boolean canDespawnNow() {
        return !isTamed() && !getLeashed()
            && !(this.riddenByEntity instanceof EntityPlayer)
            && !AgeLock.isLocked(this)
            && !isNoDespawnRequired();
    }

    @Override
    protected boolean isPanicking() {
        return super.isPanicking() || this.ai.goalSelector.isRunning(this.traderPanic);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("DespawnDelay", this.despawnDelay);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.despawnDelay = tag.hasKey("DespawnDelay") ? tag.getInteger("DespawnDelay") : DEFAULT_DESPAWN_DELAY;
    }
}
