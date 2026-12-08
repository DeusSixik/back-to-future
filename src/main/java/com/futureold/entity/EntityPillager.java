package com.futureold.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.block.BlockBanner;
import com.futureold.entity.ai.Goals;
import com.futureold.entity.ai.MonsterGoals;
import com.futureold.item.Crossbows;
import com.futureold.item.ItemCrossbow;
import com.futureold.item.ModItems;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * 26.3's pillager: an illager with a crossbow, 0.6 by 1.95 (eyes at 0.85 of it), health 24, speed 0.35, attack 5,
 * follow range 32. Its goals as 26.3's: floats, flees creakings within 8, holds its ground as a patrol (10 blocks),
 * shoots its crossbow within 8 (RangedCrossbowAttackGoal), patrols (EntityModRaider), strolls at 0.6, looks at players
 * and mobs within 15; it answers what hurt it but raiders (1.7.10's witch is 26.3's raider too), calling the
 * pillagers near on it, and targets players, villagers (not babies: EntityModIllager) and iron golems. Its arms hold
 * the crossbow up at what it looks at, or pull it while charging (watched for the clients); it shoots it with power
 * 1.6.
 * <p>
 * It spawns with a crossbow (Mob's armor not), enchanted as Mob's spawn equipment, and one time in 300 with Piercing
 * I (pillager_spawn_crossbow); a captain drops an ominous bottle of a level 1 to 5 (its loot table: amplifier 0 to 4,
 * the bottle's damage), and its banner (EntityModRaider). It picks items up only after being loaded (26.3 sets that
 * only when it reads its save), and then only banners, by Raider's and Mob's rules (the white ones a raid wants
 * would go to its five slots, "Inventory", but as in 26.3 a banner goes to Raider's first). Mob's left hand is never its main one, its off hand not there (1.7.10's
 * mobs have neither: the 26.3 off hand's arrows or rockets are not shot).
 * <p>
 * A raid's buffs (applyRaidBuffs): by the raid's odds, a new crossbow with Quick Charge I after wave 3, II after wave 5.
 */
public class EntityPillager extends EntityModIllager implements MonsterGoals.CrossbowAttackMob {

    private static final int DATA_CHARGING_CROSSBOW = 21;
    private static final int INVENTORY_SIZE = 5;

    private final ItemStack[] inventory = new ItemStack[INVENTORY_SIZE];

    public EntityPillager(World world) {
        super(world);
        setSize(0.6F, 1.95F);
        this.experienceValue = 5;
        registerRaiderGoals();
        registerGoals();
    }

    /** 26.3's client tracking range: 8 chunks. */
    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityPillager.class, "pillager", 56, mod, 128, 3, true);
    }

    private void registerGoals() {
        this.ai.goalSelector.addGoal(0, new Goals.Float(this.ai));
        this.ai.goalSelector.addGoal(1, new Goals.AvoidEntity(this.ai, EntityCreaking.class, 8.0F, 1.0D, 1.2D));
        this.ai.goalSelector.addGoal(2, new HoldGroundAttack(this, 10.0F));
        this.ai.goalSelector.addGoal(3, new MonsterGoals.RangedCrossbowAttack(this.ai, 1.0D, 8.0F));
        this.ai.goalSelector.addGoal(8, new Goals.RandomStroll(this.ai, 0.6D));
        this.ai.goalSelector.addGoal(9, new Goals.LookAtPlayer(this.ai, EntityPlayer.class, 15.0F, 1.0F));
        this.ai.goalSelector.addGoal(10, new Goals.LookAtPlayer(this.ai, EntityLiving.class, 15.0F, 0.02F));
        this.ai.targetSelector.addGoal(
            1,
            new Goals.HurtByTarget(this.ai, EntityModRaider.class, EntityWitch.class).setAlertOthers());
        this.ai.targetSelector.addGoal(2, new Goals.NearestAttackableTarget(this.ai, EntityPlayer.class, true));
        this.ai.targetSelector.addGoal(3, new Goals.NearestAttackableTarget(this.ai, EntityVillager.class, false));
        this.ai.targetSelector.addGoal(3, new Goals.NearestAttackableTarget(this.ai, EntityIronGolem.class, true));
    }

    /** createAttributes: Monster's, health 24, speed 0.35, attack 5, follow range 32. */
    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(24.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_CHARGING_CROSSBOW, (byte) 0);
    }

    // ------------------------------------------------------------------ the crossbow

    public boolean isChargingCrossbow() {
        return this.dataWatcher.getWatchableObjectByte(DATA_CHARGING_CROSSBOW) != 0;
    }

    @Override
    public void setChargingCrossbow(boolean charging) {
        this.dataWatcher.updateObject(DATA_CHARGING_CROSSBOW, (byte) (charging ? 1 : 0));
    }

    @Override
    public ItemStack getUseItem() {
        return isUsingItem() ? getHeldItem() : null;
    }

    private boolean isHoldingCrossbow() {
        ItemStack held = getHeldItem();
        return held != null && held.getItem() instanceof ItemCrossbow;
    }

    /** getArmPose: charging, holding a crossbow, aggressive, or neutral. */
    @Override
    public ArmPose getArmPose() {
        if (isChargingCrossbow()) {
            return ArmPose.CROSSBOW_CHARGE;
        }
        if (isHoldingCrossbow()) {
            return ArmPose.CROSSBOW_HOLD;
        }
        return isAggressive() ? ArmPose.ATTACKING : ArmPose.NEUTRAL;
    }

    /** performRangedAttack: performCrossbowAttack at 1.6, then onCrossbowAttackPerformed (noActionTime 0). */
    @Override
    public void performRangedAttack(EntityLivingBase target, float power) {
        Crossbows.performMobAttack(this, 1.6F, this.ai.getTarget());
        this.entityAge = 0;
    }

    /** LivingEntity.tick uses its item before its AI. */
    @Override
    protected boolean useTickBeforeAi() {
        return true;
    }

    /** The crossbow's onUseTick with the ticks left (its charging sounds and loading). */
    @Override
    protected void tickUse(ItemStack held, int ticksUsed) {
        if (held.getItem() instanceof ItemCrossbow) {
            ((ItemCrossbow) held.getItem()).onUseTick(this.worldObj, this, held, 72000 - ticksUsed);
        }
    }

    // ------------------------------------------------------------------ spawning

    /**
     * finalizeSpawn: a crossbow, its enchanting (Mob's, and Piercing I one time in 300), then Raider's and
     * PatrollingMonster's.
     */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData groupData) {
        populateDefaultEquipmentSlots();
        Monsters.enchantEquipment(this);
        enchantSpawnedWeapon();
        return super.onSpawnWithEgg(groupData);
    }

    /** populateDefaultEquipmentSlots: the crossbow in hand (Mob's armor not). */
    @Override
    protected void populateDefaultEquipmentSlots() {
        setCurrentItemOrArmor(0, ModItems.stack("crossbow", 1));
    }

    /** enchantSpawnedWeapon past Mob's: one time in 300, Piercing I on the crossbow (pillager_spawn_crossbow). */
    private void enchantSpawnedWeapon() {
        ItemStack weapon = getHeldItem();
        if (this.rand.nextInt(300) == 0 && weapon != null
            && weapon.getItem() instanceof ItemCrossbow
            && Crossbows.PIERCING != null
            && Crossbows.level(Crossbows.PIERCING, weapon) < 1) {
            weapon.addEnchantment(Crossbows.PIERCING, 1);
        }
    }

    /** getMaxSpawnClusterSize: one. */
    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** getWalkTargetValue: every place alike (not Monster's darker). */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return 0.0F;
    }

    // ------------------------------------------------------------------ items

    /** getPreferredWeaponType: pillager_preferred_weapons (the crossbow). */
    @Override
    public boolean isPreferredWeapon(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemCrossbow;
    }

    @Override
    public boolean hasPreferredWeapon() {
        return true;
    }

    /**
     * pickUpItem: a banner by Raider's (out of a raid, Mob's); the rest only if wanted (wantsItem: a white banner in
     * an active raid, to its slots), else left lying.
     */
    @Override
    public boolean pickUpItem(EntityItem item) {
        ItemStack stack = item.getEntityItem();
        if (stack.getItem() instanceof BlockBanner.ItemBanner) {
            return super.pickUpItem(item);
        }
        if (wantsItem(stack)) {
            onItemPickup(item, stack.stackSize);
            ItemStack remainder = addToInventory(stack.copy());
            if (remainder == null) {
                item.setDead();
            } else {
                stack.stackSize = remainder.stackSize;
                item.setEntityItemStack(stack);
            }
        }
        return true;
    }

    /** wantsItem: a white banner, in an active raid (a banner goes to Raider's first: never, as in 26.3). */
    private boolean wantsItem(ItemStack stack) {
        return hasActiveRaid() && stack.getItem() == BlockBanner.itemsByColor()
            .get("white");
    }

    /** SimpleContainer.addItem: onto stacks of the same, then into empty slots; what is left, or null. */
    private ItemStack addToInventory(ItemStack stack) {
        for (int i = 0; i < INVENTORY_SIZE && stack.stackSize > 0; i++) {
            ItemStack s = this.inventory[i];
            if (s != null && s.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(s, stack)) {
                int move = Math.min(stack.stackSize, Math.min(s.getMaxStackSize(), 64) - s.stackSize);
                if (move > 0) {
                    s.stackSize += move;
                    stack.stackSize -= move;
                }
            }
        }
        for (int i = 0; i < INVENTORY_SIZE && stack.stackSize > 0; i++) {
            if (this.inventory[i] == null) {
                this.inventory[i] = stack.copy();
                stack.stackSize = 0;
            }
        }
        return stack.stackSize > 0 ? stack : null;
    }

    /**
     * applyRaidBuffs: by the raid's odds, after wave 3 a new crossbow with Quick Charge I, after wave 5 II
     * (raid/pillager_post_wave_*).
     */
    @Override
    public void applyRaidBuffs(int wave, boolean isCaptain) {
        if (this.raid == null || !(this.rand.nextFloat() <= this.raid.getEnchantOdds())) {
            return;
        }
        int level = wave > this.raid.getNumGroups(net.minecraft.world.EnumDifficulty.NORMAL) ? 2
            : wave > this.raid.getNumGroups(net.minecraft.world.EnumDifficulty.EASY) ? 1 : 0;
        if (level > 0 && Crossbows.QUICK_CHARGE != null) {
            ItemStack crossbow = ModItems.stack("crossbow", 1);
            if (crossbow != null) {
                crossbow.addEnchantment(Crossbows.QUICK_CHARGE, level);
                setCurrentItemOrArmor(0, crossbow);
            }
        }
    }

    /**
     * The captain's loot table: an ominous bottle of a level 0 to 4 (the bottle's damage). Its crossbow and banner
     * fall as equipment.
     */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (isCaptain()) {
            ItemStack bottle = ModItems.stack("ominous_bottle", 1);
            if (bottle != null) {
                bottle.setItemDamage(this.rand.nextInt(5));
                entityDropItem(bottle, 0.0F);
            }
        }
    }

    // ------------------------------------------------------------------ sounds

    private static String sound(String event) {
        return FutureOld.MOD_ID + ":entity.pillager." + event;
    }

    @Override
    protected String getLivingSound() {
        return sound("ambient");
    }

    @Override
    protected String getHurtSound() {
        return sound("hurt");
    }

    @Override
    protected String getDeathSound() {
        return sound("death");
    }

    @Override
    public String getCelebrateSound() {
        return sound("celebrate");
    }

    @Override
    protected String getSwimSound() {
        return "game.hostile.swim";
    }

    @Override
    protected String getSplashSound() {
        return "game.hostile.swim.splash";
    }

    // ------------------------------------------------------------------ riding

    /** EntityType.passengerAttachments: 2.0 up. */
    @Override
    public double getMountedYOffset() {
        return 2.0D;
    }

    /** EntityType.ridingOffset: 0.6 into its vehicle. */
    @Override
    public double getYOffset() {
        return -0.6D;
    }

    // ------------------------------------------------------------------ saving

    /** addAdditionalSaveData: InventoryCarrier's "Inventory" (the stacks in their order). */
    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (ItemStack s : this.inventory) {
            if (s != null) {
                list.appendTag(s.writeToNBT(new NBTTagCompound()));
            }
        }
        tag.setTag("Inventory", list);
    }

    /** readAdditionalSaveData: its slots, and it picks items up from now on. */
    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        NBTTagList list = tag.getTagList("Inventory", 10);
        java.util.Arrays.fill(this.inventory, null);
        for (int i = 0; i < list.tagCount() && i < INVENTORY_SIZE; i++) {
            this.inventory[i] = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
        }
        setCanPickUpLoot(true);
    }
}
