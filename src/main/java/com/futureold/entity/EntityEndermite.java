package com.futureold.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.entity.ai.AiMob;
import com.futureold.entity.ai.Goals;
import com.futureold.entity.ai.GroundPathNavigation;
import com.futureold.entity.ai.LookControl;
import com.futureold.entity.ai.MobAi;
import com.futureold.entity.ai.MoveControl;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's Endermite: a small monster (0.4 by 0.3) that bites players, and whoever hurt it (with the other endermites
 * near), trailing portal particles; one that is not persistent (a name tag) is gone after 2400 ticks of life
 * ("Lifetime"). Its body always faces where it looks. It comes from a thrown ender pearl (1 in 20 where the thrower
 * stood, entity/Endermites) and spawners, and endermen hunt it; it is an arthropod (bane of arthropods) and walks on
 * powder snow (entity_tags.json).
 *
 * <p>
 * MovementEmission.EVENTS: its steps make vibrations but no sound (its step sound is never played in 26.3 either).
 * It does not spawn naturally in 26.3, so its spawn rule's "no player within 5" (natural spawns only) never applies.
 */
public class EntityEndermite extends EntityMob implements AiMob {

    private static final int MAX_LIFE = 2400;

    private final MobAi ai;
    private int life;

    public EntityEndermite(World world) {
        super(world);
        setSize(0.4F, 0.3F);
        this.experienceValue = 3;
        this.ai = new MobAi(this);
        this.ai.moveControl = new MoveControl(this.ai);
        this.ai.lookControl = new LookControl(this.ai);
        this.ai.navigation = new GroundPathNavigation(this.ai);
        // registerGoals
        this.ai.goalSelector.addGoal(1, new Goals.Float(this.ai));
        this.ai.goalSelector.addGoal(1, new Goals.ClimbOnTopOfPowderSnow(this.ai));
        this.ai.goalSelector.addGoal(2, new Goals.MeleeAttack(this.ai, 1.0D, false));
        this.ai.goalSelector.addGoal(3, new Goals.WaterAvoidingRandomStroll(this.ai, 1.0D, 0.001F));
        this.ai.goalSelector.addGoal(7, new Goals.LookAtPlayer(this.ai, 8.0F));
        this.ai.goalSelector.addGoal(8, new Goals.RandomLookAround(this.ai));
        this.ai.targetSelector.addGoal(1, new Goals.HurtByTarget(this.ai).setAlertOthers());
        this.ai.targetSelector.addGoal(2, new Goals.NearestAttackableTarget(this.ai, EntityPlayer.class, true));
    }

    /** 26.3's client tracking range: 8 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityEndermite.class, "endermite", 22, mod, 128, 3, true);
    }

    @Override
    public MobAi ai() {
        return this.ai;
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    /** createAttributes: Monster's (follow range 16), health 8, speed 0.25, attack damage 2. */
    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(8.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2.0D);
    }

    @Override
    public float getEyeHeight() {
        return 0.13F;
    }

    /** Monster.getWalkTargetValue: darker is better (0.5 less the brightness). */
    @Override
    public float getWalkTargetValue(int x, int y, int z) {
        return 0.5F - this.worldObj.getLightBrightness(x, y, z);
    }

    @Override
    protected void updateAITasks() {
        this.entityAge++;
        despawnEntity();
        this.ai.serverAiStep(() -> {});
        this.isJumping = this.ai.jumping;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.worldObj.isRemote) {
            this.ai.hurtBy(source);
        }
        return hurt;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return this.ai.doHurtTarget(target);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    // ------------------------------------------------------------------ tick

    /** tick: its body takes its look first. */
    @Override
    public void onUpdate() {
        this.renderYawOffset = this.rotationYaw;
        super.onUpdate();
    }

    /** setYBodyRot: wherever its body turns, it looks. */
    @Override
    protected float func_110146_f(float yaw, float walked) {
        float result = super.func_110146_f(yaw, walked);
        this.rotationYaw = this.renderYawOffset;
        return result;
    }

    /** aiStep: two portal particles a tick (client); its life counts unless it is persistent (server). */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 2; i++) {
                this.worldObj.spawnParticle(
                    "portal",
                    this.posX + this.width * (2.0D * this.rand.nextDouble() - 1.0D) * 0.5D,
                    this.boundingBox.minY + this.height * this.rand.nextDouble(),
                    this.posZ + this.width * (2.0D * this.rand.nextDouble() - 1.0D) * 0.5D,
                    (this.rand.nextDouble() - 0.5D) * 2.0D,
                    -this.rand.nextDouble(),
                    (this.rand.nextDouble() - 0.5D) * 2.0D);
            }
        } else {
            if (!isNoDespawnRequired()) {
                this.life++;
            }
            if (this.life >= MAX_LIFE) {
                setDead();
            }
        }
    }

    /**
     * Entity.updateInWaterStateAndDoFluidPushing: in water by 26.3's test ({@link Goals#touchesWater}), pushed by its
     * current, with the splash of getting in. 1.7.10 takes 0.4 off the top and bottom of the box first, which leaves
     * nothing of the endermite's 0.3: it never knew it was in water, so it did not float (FloatGoal) and drowned.
     */
    @Override
    public boolean handleWaterMovement() {
        if (!Goals.touchesWater(this)) {
            return super.handleWaterMovement();
        }
        this.worldObj
            .handleMaterialAcceleration(this.boundingBox.contract(0.001D, 0.001D, 0.001D), Material.water, this);
        if (!this.inWater && this.ticksExisted > 0) {
            float f = MathHelper.sqrt_double(
                this.motionX * this.motionX * 0.2D + this.motionY * this.motionY + this.motionZ * this.motionZ * 0.2D)
                * 0.2F;
            playSound(getSplashSound(), Math.min(f, 1.0F), 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
            float y = MathHelper.floor_double(this.boundingBox.minY) + 1.0F;
            for (int i = 0; i < 1.0F + this.width * 20.0F; i++) {
                float dx = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
                float dz = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
                this.worldObj.spawnParticle(
                    "bubble",
                    this.posX + dx,
                    y,
                    this.posZ + dz,
                    this.motionX,
                    this.motionY - this.rand.nextFloat() * 0.2F,
                    this.motionZ);
                this.worldObj
                    .spawnParticle("splash", this.posX + dx, y, this.posZ + dz, this.motionX, this.motionY, this.motionZ);
            }
        }
        this.fallDistance = 0.0F;
        this.inWater = true;
        extinguish();
        return true;
    }

    /** checkAnyLightMonsterSpawnRules: any light, not in peaceful. */
    @Override
    public boolean getCanSpawnHere() {
        return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox)
                .isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    // ------------------------------------------------------------------ sounds

    @Override
    protected String getLivingSound() {
        return FutureOld.MOD_ID + ":entity.endermite.ambient";
    }

    @Override
    protected String getHurtSound() {
        return FutureOld.MOD_ID + ":entity.endermite.hurt";
    }

    @Override
    protected String getDeathSound() {
        return FutureOld.MOD_ID + ":entity.endermite.death";
    }

    /** MovementEmission.EVENTS: no step sounds. */
    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {}

    /** Its loot table is empty. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {}

    // ------------------------------------------------------------------ saving

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Lifetime", this.life);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.life = tag.getInteger("Lifetime");
    }
}
