package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.item.ModItems;

/**
 * The armor stand, as 26.3's ArmorStand (without arms or poses, its defaults): it wears armor and holds an item in
 * its hand. Using armor on it puts it on (swapping what it wore); an empty hand takes off the piece at the height
 * clicked (feet, legs, chest, head, else the held item). Two hits in quick succession break it, dropping it and what
 * it had; the first only shakes it. Fire wears it down. Equipment: 0 the hand, 1 feet, 2 legs, 3 chest, 4 head.
 */
public class EntityArmorStand extends EntityLivingBase {

    private final ItemStack[] equipment = new ItemStack[5];
    /** World time of the last hit, for the second hit and the shake. */
    public long lastHit;

    public EntityArmorStand(World world) {
        super(world);
        setSize(0.5F, 1.975F);
    }

    public EntityArmorStand(World world, double x, double y, double z, float yaw) {
        this(world);
        setLocationAndAngles(x, y, z, yaw, 0.0F);
        this.renderYawOffset = this.prevRenderYawOffset = this.rotationYawHead = this.prevRotationYawHead = yaw;
    }

    @Override
    public ItemStack getHeldItem() {
        return this.equipment[0];
    }

    @Override
    public ItemStack getEquipmentInSlot(int slot) {
        return this.equipment[slot];
    }

    @Override
    public void setCurrentItemOrArmor(int slot, ItemStack stack) {
        this.equipment[slot] = stack;
    }

    @Override
    public ItemStack[] getLastActiveItems() {
        return this.equipment;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity e) {}

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        // It does not turn by itself
        this.renderYawOffset = this.prevRenderYawOffset = this.rotationYaw;
        this.rotationYawHead = this.prevRotationYawHead = this.rotationYaw;
    }

    @Override
    protected boolean isAIEnabled() {
        return false;
    }

    // ------------------------------------------------------------------ using it

    /** 26.3's getClickedSlot: by the height of the click on it. */
    private int slotAt(double h) {
        if (h >= 0.1D && h < 0.55D && this.equipment[1] != null) {
            return 1;
        }
        if (h >= 0.9D && h < 1.6D && this.equipment[3] != null) {
            return 3;
        }
        if (h >= 0.4D && h < 1.2D && this.equipment[2] != null) {
            return 2;
        }
        if (h >= 1.6D && this.equipment[4] != null) {
            return 4;
        }
        return 0;
    }

    /** The height on the stand the player looks at. */
    private double clickedHeight(EntityPlayer player) {
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1.0F);
        Vec3 end = eye.addVector(look.xCoord * 5, look.yCoord * 5, look.zCoord * 5);
        MovingObjectPosition hit = this.boundingBox.calculateIntercept(eye, end);
        return hit == null ? 1.0D : hit.hitVec.yCoord - this.posY;
    }

    /** The slot of a piece of armor (1 feet .. 4 head), or 0. */
    private static int armorSlot(ItemStack stack) {
        if (stack.getItem() instanceof ItemArmor) {
            return 4 - ((ItemArmor) stack.getItem()).armorType;
        }
        for (int type = 0; type < 4; type++) {
            if (stack.getItem()
                .isValidArmor(stack, type, null)) {
                return 4 - type;
            }
        }
        return 0;
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (this.worldObj.isRemote) {
            return true;
        }
        ItemStack held = player.getCurrentEquippedItem();
        int slot = held == null ? slotAt(clickedHeight(player)) : armorSlot(held);
        ItemStack worn = this.equipment[slot];
        if (held == null && worn == null) {
            return false;
        }
        if (player.capabilities.isCreativeMode && held != null) {
            ItemStack copy = held.copy();
            copy.stackSize = 1;
            this.equipment[slot] = copy;
            return true;
        }
        if (held != null && held.stackSize > 1) {
            if (worn != null) {
                return false;
            }
            ItemStack one = held.splitStack(1);
            this.equipment[slot] = one;
            return true;
        }
        this.equipment[slot] = held;
        player.inventory.setInventorySlotContents(player.inventory.currentItem, worn);
        return true;
    }

    // ------------------------------------------------------------------ breaking it

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.worldObj.isRemote || this.isDead || isEntityInvulnerable()) {
            return false;
        }
        if (source == DamageSource.outOfWorld) {
            setDead();
            return false;
        }
        if (source.isExplosion()) {
            breakAndDrop();
            return false;
        }
        if (source.isFireDamage()) {
            // Fire wears it down a little at a time
            float health = getHealth() - (isBurning() ? 0.15F : 4.0F);
            if (health <= 0.5F) {
                breakAndDrop();
            } else {
                setHealth(health);
            }
            return false;
        }
        Entity by = source.getEntity();
        if (source.getSourceOfDamage() instanceof EntityArrow) {
            breakAndDrop();
            return false;
        }
        if (!(by instanceof EntityPlayer)) {
            return false;
        }
        if (((EntityPlayer) by).capabilities.isCreativeMode) {
            playBreakSound();
            setDead();
            return false;
        }
        long now = this.worldObj.getTotalWorldTime();
        if (now - this.lastHit > 5L) {
            this.lastHit = now;
            this.worldObj.setEntityState(this, (byte) 32);
            this.worldObj.playSoundAtEntity(this, FutureOld.MOD_ID + ":entity.armor_stand.hit", 1.0F, 1.0F);
        } else {
            breakAndDrop();
        }
        return true;
    }

    @Override
    public void handleHealthUpdate(byte id) {
        if (id == 32) {
            this.lastHit = this.worldObj.getTotalWorldTime();
        } else {
            super.handleHealthUpdate(id);
        }
    }

    private void playBreakSound() {
        this.worldObj.playSoundAtEntity(this, FutureOld.MOD_ID + ":entity.armor_stand.break", 1.0F, 1.0F);
    }

    /** The middle click: the stand itself, as 26.3's getPickResult. */
    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return ModItems.stack("armor_stand", 1);
    }

    private void breakAndDrop() {
        playBreakSound();
        drop(ModItems.stack("armor_stand", 1));
        for (int i = 0; i < this.equipment.length; i++) {
            drop(this.equipment[i]);
            this.equipment[i] = null;
        }
        setDead();
    }

    private void drop(ItemStack stack) {
        if (stack != null) {
            EntityItem item = new EntityItem(this.worldObj, this.posX, this.posY + 0.5D, this.posZ, stack);
            item.delayBeforeCanPickup = 10;
            this.worldObj.spawnEntityInWorld(item);
        }
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected void fall(float distance) {}

    // ------------------------------------------------------------------ saving

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (ItemStack s : this.equipment) {
            NBTTagCompound c = new NBTTagCompound();
            if (s != null) {
                s.writeToNBT(c);
            }
            list.appendTag(c);
        }
        tag.setTag("Equipment", list);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        NBTTagList list = tag.getTagList("Equipment", 10);
        for (int i = 0; i < this.equipment.length && i < list.tagCount(); i++) {
            this.equipment[i] = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
        }
    }

}
