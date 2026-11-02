package com.futureold.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.item.ModItems;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

/**
 * Boats, rafts and their chest kinds, as 26.3's AbstractBoat: the rider turns the boat with left and right (by a
 * degree a tick, kept by its momentum) and drives it forward (0.04 a tick) or back (0.005); it floats on water, slides
 * on land by the slipperiness of the blocks under it (ice!), sinks under flowing water and throws off its rider after
 * 3 seconds under water. It does not break on what it hits or falls on: only blows (40 damage, in tens per point;
 * creative at once). The paddles row, with their sound. A chest boat opens its chest to a sneaking player.
 */
public class EntityModBoat extends Entity implements IEntityAdditionalSpawnData, IInventory {

    public static final String[] TYPES = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
        "cherry", "pale_oak", "poplar", "bamboo" };

    private enum Status {
        IN_WATER,
        UNDER_WATER,
        UNDER_FLOWING_WATER,
        ON_LAND,
        IN_AIR
    }

    private static final int HURT_TIME = 17;
    private static final int HURT_DIR = 18;
    private static final int DAMAGE = 19;
    private static final int PADDLE_LEFT = 20;
    private static final int PADDLE_RIGHT = 21;
    private static final int BUBBLE_TIME = 22;

    public int type;
    public boolean chest;
    private final ItemStack[] items = new ItemStack[27];

    private Status status;
    private Status previousStatus;
    private double waterLevel;
    private float landFriction;
    private float deltaRotation;
    private int outOfControlTicks;
    public final float[] paddlePositions = new float[2];

    /** 26.3's bubble column under it: over one this tick, and which way it goes (server). */
    private boolean aboveColumn;
    private boolean columnDown;
    /** How much it rocks, and the rocking angle (client). */
    private float bubbleMultiplier;
    private float bubbleAngle;
    private float bubbleAngleO;

    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;

    public EntityModBoat(World world) {
        super(world);
        this.preventEntitySpawning = true;
        setSize(1.375F, 0.5625F);
        this.yOffset = 0.0F;
    }

    public EntityModBoat(World world, double x, double y, double z, float yaw, int type, boolean chest) {
        this(world);
        this.type = type;
        this.chest = chest;
        setPosition(x, y, z);
        this.rotationYaw = this.prevRotationYaw = yaw;
        this.prevPosX = x;
        this.prevPosY = y;
        this.prevPosZ = z;
    }

    public boolean isRaft() {
        return TYPES[this.type].equals("bamboo");
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(HURT_TIME, 0);
        this.dataWatcher.addObject(HURT_DIR, 1);
        this.dataWatcher.addObject(DAMAGE, 0.0F);
        this.dataWatcher.addObject(PADDLE_LEFT, (byte) 0);
        this.dataWatcher.addObject(PADDLE_RIGHT, (byte) 0);
        this.dataWatcher.addObject(BUBBLE_TIME, 0);
    }

    public int hurtTime() {
        return this.dataWatcher.getWatchableObjectInt(HURT_TIME);
    }

    public int hurtDir() {
        return this.dataWatcher.getWatchableObjectInt(HURT_DIR);
    }

    public float damage() {
        return this.dataWatcher.getWatchableObjectFloat(DAMAGE);
    }

    public boolean paddle(int side) {
        return this.dataWatcher.getWatchableObjectByte(side == 0 ? PADDLE_LEFT : PADDLE_RIGHT) != 0;
    }

    private void setPaddles(boolean left, boolean right) {
        this.dataWatcher.updateObject(PADDLE_LEFT, (byte) (left ? 1 : 0));
        this.dataWatcher.updateObject(PADDLE_RIGHT, (byte) (right ? 1 : 0));
    }

    /** 26.3's getBubbleAngle: the rocking over a bubble column, in degrees. */
    public float bubbleAngle(float partial) {
        return this.bubbleAngleO + (this.bubbleAngle - this.bubbleAngleO) * partial;
    }

    /** The middle click: its item (creative), or the one in the inventory (Forge's pick). */
    @Override
    public ItemStack getPickedResult(net.minecraft.util.MovingObjectPosition target) {
        return itemOf(this.type, this.chest);
    }

    /** 26.3's getRowingTime: where the paddle is in its stroke. */
    public float rowingTime(int side, float partial) {
        return paddle(side) ? this.paddlePositions[side] - (float) (Math.PI / 8) * (1.0F - partial) : 0.0F;
    }

    // ------------------------------------------------------------------ collisions

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity e) {
        return e.boundingBox;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.boundingBox;
    }

    @Override
    public boolean canBePushed() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public double getMountedYOffset() {
        // The rider's feet 0.45 below the bottom (26.3's seat); a raft sits higher
        return isRaft() ? 0.25D : 0.05D;
    }

    // ------------------------------------------------------------------ hits

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) {
            return false;
        }
        if (this.worldObj.isRemote || this.isDead) {
            return true;
        }
        if (source instanceof EntityDamageSourceIndirect && source.getEntity() != null
            && source.getEntity() == this.riddenByEntity) {
            return false;
        }
        this.dataWatcher.updateObject(HURT_DIR, -hurtDir());
        this.dataWatcher.updateObject(HURT_TIME, 10);
        this.dataWatcher.updateObject(DAMAGE, damage() + amount * 10.0F);
        setBeenAttacked();
        boolean creative = source.getEntity() instanceof EntityPlayer
            && ((EntityPlayer) source.getEntity()).capabilities.isCreativeMode;
        if (creative || damage() > 40.0F) {
            if (!creative) {
                drop();
            }
            setDead();
        }
        return true;
    }

    private void drop() {
        ItemStack item = itemOf(this.type, this.chest);
        if (item != null) {
            entityDropItem(item, 0.0F);
        }
        for (int i = 0; i < this.items.length; i++) {
            if (this.items[i] != null) {
                entityDropItem(this.items[i], 0.0F);
                this.items[i] = null;
            }
        }
    }

    /** The item of a boat: vanilla's for the oak one. */
    public static ItemStack itemOf(int type, boolean chest) {
        if (type == 0 && !chest) {
            return new ItemStack(Items.boat);
        }
        String w = TYPES[type];
        return ModItems.stack(w + (chest ? "_chest_" : "_") + (w.equals("bamboo") ? "raft" : "boat"), 1);
    }

    @Override
    protected void updateFallState(double dy, boolean onGround) {
        // A boat does not break when it falls
        this.fallDistance = 0.0F;
    }

    // ------------------------------------------------------------------ riding

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (this.chest && player.isSneaking()) {
            if (!this.worldObj.isRemote) {
                player.displayGUIChest(this);
            }
            return true;
        }
        if (this.riddenByEntity != null && this.riddenByEntity != player || player.isSneaking()) {
            return false;
        }
        if (!this.worldObj.isRemote && this.outOfControlTicks < 60) {
            player.mountEntity(this);
        }
        return true;
    }

    /** The rider sits, turns with the boat and looks at most 105 degrees aside (26.3's clampRotation). */
    @Override
    public void updateRiderPosition() {
        Entity rider = this.riddenByEntity;
        if (rider == null) {
            return;
        }
        double forward = this.chest ? 0.15D : 0.0D;
        double yaw = Math.toRadians(this.rotationYaw);
        rider.setPosition(
            this.posX - Math.sin(yaw) * forward,
            this.posY + getMountedYOffset() + rider.getYOffset(),
            this.posZ + Math.cos(yaw) * forward);
        rider.rotationYaw += this.deltaRotation;
        if (rider instanceof EntityLivingBase) {
            ((EntityLivingBase) rider).renderYawOffset = this.rotationYaw;
        }
        clampRider(rider);
    }

    /** 26.3's clampRotation: the rider looks at most 105 degrees aside from the boat. */
    public void clampRider(Entity rider) {
        float f = MathHelper.wrapAngleTo180_float(rider.rotationYaw - this.rotationYaw);
        float clamped = MathHelper.clamp_float(f, -105.0F, 105.0F);
        rider.prevRotationYaw += clamped - f;
        rider.rotationYaw += clamped - f;
        if (rider instanceof EntityLivingBase) {
            ((EntityLivingBase) rider).rotationYawHead = rider.rotationYaw;
        }
    }

    /** Whether this side moves the boat: the server, or the client of its rider. */
    private boolean simulated() {
        if (!this.worldObj.isRemote) {
            return true;
        }
        return this.riddenByEntity instanceof EntityLivingBase
            && ((EntityLivingBase) this.riddenByEntity).isClientWorld();
    }

    // ------------------------------------------------------------------ the tick

    @Override
    public void onUpdate() {
        this.previousStatus = this.status;
        this.status = status();
        if (this.status == Status.UNDER_WATER || this.status == Status.UNDER_FLOWING_WATER) {
            this.outOfControlTicks++;
        } else {
            this.outOfControlTicks = 0;
        }
        if (!this.worldObj.isRemote && this.outOfControlTicks >= 60 && this.riddenByEntity != null) {
            this.riddenByEntity.mountEntity(null);
        }
        if (!this.worldObj.isRemote) {
            if (hurtTime() > 0) {
                this.dataWatcher.updateObject(HURT_TIME, hurtTime() - 1);
            }
            if (damage() > 0.0F) {
                this.dataWatcher.updateObject(DAMAGE, damage() - 1.0F);
            }
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        super.onUpdate();
        if (simulated()) {
            this.lerpSteps = 0;
            if (!(this.riddenByEntity instanceof EntityPlayer)) {
                setPaddles(false, false);
            }
            floatBoat();
            control();
            moveEntity(this.motionX, this.motionY, this.motionZ);
        } else {
            lerp();
        }
        for (int i = 0; i < 2; i++) {
            if (paddle(i)) {
                float p = this.paddlePositions[i];
                if (!this.worldObj.isRemote && p % (float) (Math.PI * 2) <= (float) (Math.PI / 4)
                    && (p + (float) (Math.PI / 8)) % (float) (Math.PI * 2) >= (float) (Math.PI / 4)) {
                    paddleSound(i);
                }
                this.paddlePositions[i] = p + (float) (Math.PI / 8);
            } else {
                this.paddlePositions[i] = 0.0F;
            }
        }
        findColumn();
        tickBubbleColumn();
        if (!this.worldObj.isRemote) {
            @SuppressWarnings("unchecked")
            List<Entity> near = new ArrayList<>(
                this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.2D, -0.01D, 0.2D)));
            for (Entity e : near) {
                if (e != this.riddenByEntity && e.canBePushed() && e instanceof EntityModBoat) {
                    e.applyEntityCollision(this);
                }
            }
        }
    }

    /**
     * 26.3's onAboveBubbleColumn: over the top of a column (a source in it with no water above) it starts to rock,
     * for 60 ticks, splashing now and then.
     */
    private void findColumn() {
        if (this.worldObj.isRemote) {
            return;
        }
        AxisAlignedBB bb = this.boundingBox;
        for (int x = MathHelper.floor_double(bb.minX); x <= MathHelper.floor_double(bb.maxX - 1.0E-6D); x++) {
            for (int y = MathHelper.floor_double(bb.minY); y <= MathHelper.floor_double(bb.maxY - 1.0E-6D); y++) {
                for (int z = MathHelper.floor_double(bb.minZ); z <= MathHelper.floor_double(bb.maxZ - 1.0E-6D); z++) {
                    if (!com.futureold.block.Water.isSource(this.worldObj, x, y, z)
                        || isWater(this.worldObj.getBlock(x, y + 1, z))) {
                        continue;
                    }
                    int c = com.futureold.block.WaterEvents.column(this.worldObj, x, y, z);
                    if (c == 0) {
                        continue;
                    }
                    this.aboveColumn = true;
                    this.columnDown = c < 0;
                    if (this.dataWatcher.getWatchableObjectInt(BUBBLE_TIME) == 0) {
                        this.dataWatcher.updateObject(BUBBLE_TIME, 60);
                    }
                    if (this.status != Status.UNDER_WATER && this.rand.nextInt(100) == 0) {
                        this.worldObj.playSoundAtEntity(
                            this,
                            FutureOld.MOD_ID + ":entity.generic.splash",
                            1.0F,
                            1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
                    }
                    return;
                }
            }
        }
    }

    /**
     * 26.3's tickBubbleColumn: after 60 ticks over magma it is dragged down (its riders thrown off), over soul sand
     * thrown up.
     */
    private void tickBubbleColumn() {
        int time = this.dataWatcher.getWatchableObjectInt(BUBBLE_TIME);
        if (this.worldObj.isRemote) {
            this.bubbleMultiplier = MathHelper
                .clamp_float(this.bubbleMultiplier + (time > 0 ? 0.05F : -0.1F), 0.0F, 1.0F);
            this.bubbleAngleO = this.bubbleAngle;
            this.bubbleAngle = 10.0F * (float) Math.sin(0.5D * this.worldObj.getTotalWorldTime())
                * this.bubbleMultiplier;
            return;
        }
        if (!this.aboveColumn) {
            this.dataWatcher.updateObject(BUBBLE_TIME, 0);
            return;
        }
        if (time > 0) {
            time--;
            this.dataWatcher.updateObject(BUBBLE_TIME, time);
            if (60 - time - 1 > 0 && time == 0) {
                if (this.columnDown) {
                    this.motionY -= 0.7D;
                    if (this.riddenByEntity != null) {
                        this.riddenByEntity.mountEntity(null);
                    }
                } else {
                    this.motionY = this.riddenByEntity instanceof EntityPlayer ? 2.7D : 0.6D;
                }
                this.velocityChanged = true;
            }
        }
        this.aboveColumn = false;
    }

    private void paddleSound(int side) {
        String sound = this.status == Status.ON_LAND ? "entity.boat.paddle_land"
            : this.status == Status.IN_AIR || this.status == null ? null : "entity.boat.paddle_water";
        if (sound == null) {
            return;
        }
        double yaw = Math.toRadians(this.rotationYaw);
        double vx = -Math.sin(yaw);
        double vz = Math.cos(yaw);
        double dx = side == 1 ? -vz : vz;
        double dz = side == 1 ? vx : -vx;
        this.worldObj.playSoundEffect(
            this.posX + dx,
            this.posY,
            this.posZ + dz,
            FutureOld.MOD_ID + ":" + sound,
            1.0F,
            0.8F + 0.4F * this.rand.nextFloat());
    }

    /** 26.3's controlBoat, from the rider's keys (strafe: left +, forward: forward +). */
    private void control() {
        if (!(this.riddenByEntity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase rider = (EntityLivingBase) this.riddenByEntity;
        boolean left = rider.moveStrafing > 0.0F;
        boolean right = rider.moveStrafing < 0.0F;
        boolean up = rider.moveForward > 0.0F;
        boolean down = rider.moveForward < 0.0F;
        float f = 0.0F;
        if (left) {
            this.deltaRotation -= 1.0F;
        }
        if (right) {
            this.deltaRotation += 1.0F;
        }
        if (right != left && !up && !down) {
            f += 0.005F;
        }
        this.rotationYaw += this.deltaRotation;
        if (up) {
            f += 0.04F;
        }
        if (down) {
            f -= 0.005F;
        }
        double yaw = Math.toRadians(this.rotationYaw);
        this.motionX += Math.sin(-yaw) * f;
        this.motionZ += Math.cos(yaw) * f;
        if (rider instanceof EntityPlayer) {
            setPaddles(right && !left || up, left && !right || up);
        }
    }

    /** 26.3's floatBoat: gravity, buoyancy and the friction of where it is. */
    private void floatBoat() {
        double gravity = -0.04D;
        double buoyancy = 0.0D;
        float momentum = 0.05F;
        if (this.previousStatus == Status.IN_AIR && this.status != Status.IN_AIR && this.status != Status.ON_LAND) {
            this.waterLevel = this.boundingBox.minY + this.height;
            setPosition(this.posX, waterLevelAbove() - this.height + 0.101D, this.posZ);
            this.motionY = 0.0D;
            this.status = Status.IN_WATER;
            return;
        }
        if (this.status == Status.IN_WATER) {
            buoyancy = (this.waterLevel - this.boundingBox.minY) / this.height;
            momentum = 0.9F;
        } else if (this.status == Status.UNDER_FLOWING_WATER) {
            gravity = -7.0E-4D;
            momentum = 0.9F;
        } else if (this.status == Status.UNDER_WATER) {
            buoyancy = 0.01D;
            momentum = 0.45F;
        } else if (this.status == Status.IN_AIR) {
            momentum = 0.9F;
        } else if (this.status == Status.ON_LAND) {
            momentum = this.landFriction;
            if (this.riddenByEntity instanceof EntityPlayer) {
                this.landFriction /= 2.0F;
            }
        }
        this.motionX *= momentum;
        this.motionZ *= momentum;
        this.deltaRotation *= momentum;
        this.motionY += gravity;
        if (buoyancy > 0.0D) {
            this.motionY += buoyancy * 0.06153846D;
            this.motionY *= 0.75D;
        }
    }

    private static boolean isWater(Block b) {
        return b.getMaterial() == Material.water;
    }

    private float liquidHeight(int x, int y, int z) {
        return y + 1 - BlockLiquid.getLiquidHeightPercent(this.worldObj.getBlockMetadata(x, y, z));
    }

    private Status status() {
        Status under = underwater();
        if (under != null) {
            this.waterLevel = this.boundingBox.maxY;
            return under;
        }
        if (inWater()) {
            return Status.IN_WATER;
        }
        float glide = landGlide();
        if (glide > 0.0F) {
            this.landFriction = glide;
            return Status.ON_LAND;
        }
        return Status.IN_AIR;
    }

    private boolean inWater() {
        AxisAlignedBB bb = this.boundingBox;
        int x0 = MathHelper.floor_double(bb.minX);
        int x1 = MathHelper.ceiling_double_int(bb.maxX);
        int y0 = MathHelper.floor_double(bb.minY);
        int y1 = MathHelper.ceiling_double_int(bb.minY + 0.001D);
        int z0 = MathHelper.floor_double(bb.minZ);
        int z1 = MathHelper.ceiling_double_int(bb.maxZ);
        boolean in = false;
        this.waterLevel = -Double.MAX_VALUE;
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    if (isWater(this.worldObj.getBlock(x, y, z))) {
                        float h = liquidHeight(x, y, z);
                        this.waterLevel = Math.max(h, this.waterLevel);
                        in |= bb.minY < h;
                    }
                }
            }
        }
        return in;
    }

    private Status underwater() {
        AxisAlignedBB bb = this.boundingBox;
        double top = bb.maxY + 0.001D;
        int x0 = MathHelper.floor_double(bb.minX);
        int x1 = MathHelper.ceiling_double_int(bb.maxX);
        int y0 = MathHelper.floor_double(bb.maxY);
        int y1 = MathHelper.ceiling_double_int(top);
        int z0 = MathHelper.floor_double(bb.minZ);
        int z1 = MathHelper.ceiling_double_int(bb.maxZ);
        boolean under = false;
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    if (isWater(this.worldObj.getBlock(x, y, z)) && top < liquidHeight(x, y, z)) {
                        if (this.worldObj.getBlockMetadata(x, y, z) != 0) {
                            return Status.UNDER_FLOWING_WATER;
                        }
                        under = true;
                    }
                }
            }
        }
        return under ? Status.UNDER_WATER : null;
    }

    /** 26.3's getGroundFriction: the mean slipperiness of the blocks it touches from above. */
    private float landGlide() {
        AxisAlignedBB bb = this.boundingBox;
        AxisAlignedBB below = AxisAlignedBB
            .getBoundingBox(bb.minX, bb.minY - 0.001D, bb.minZ, bb.maxX, bb.minY, bb.maxZ);
        int x0 = MathHelper.floor_double(below.minX) - 1;
        int x1 = MathHelper.ceiling_double_int(below.maxX) + 1;
        int y0 = MathHelper.floor_double(below.minY) - 1;
        int y1 = MathHelper.ceiling_double_int(below.maxY) + 1;
        int z0 = MathHelper.floor_double(below.minZ) - 1;
        int z1 = MathHelper.ceiling_double_int(below.maxZ) + 1;
        float sum = 0.0F;
        int n = 0;
        List<AxisAlignedBB> boxes = new ArrayList<>();
        for (int x = x0; x < x1; x++) {
            for (int z = z0; z < z1; z++) {
                int edges = (x != x0 && x != x1 - 1 ? 0 : 1) + (z != z0 && z != z1 - 1 ? 0 : 1);
                if (edges == 2) {
                    continue;
                }
                for (int y = y0; y < y1; y++) {
                    if (edges > 0 && (y == y0 || y == y1 - 1)) {
                        continue;
                    }
                    Block b = this.worldObj.getBlock(x, y, z);
                    b.addCollisionBoxesToList(this.worldObj, x, y, z, below, boxes, this);
                    if (!boxes.isEmpty()) {
                        sum += b.slipperiness;
                        n++;
                    }
                    boxes.clear();
                }
            }
        }
        return n == 0 ? 0.0F : sum / n;
    }

    private double waterLevelAbove() {
        AxisAlignedBB bb = this.boundingBox;
        int x0 = MathHelper.floor_double(bb.minX);
        int x1 = MathHelper.ceiling_double_int(bb.maxX);
        int y = MathHelper.floor_double(bb.maxY);
        int z0 = MathHelper.floor_double(bb.minZ);
        int z1 = MathHelper.ceiling_double_int(bb.maxZ);
        while (true) {
            float level = 0.0F;
            boolean any = false;
            for (int x = x0; x < x1; x++) {
                for (int z = z0; z < z1; z++) {
                    if (isWater(this.worldObj.getBlock(x, y, z))) {
                        level = Math.max(
                            level,
                            1 - BlockLiquid.getLiquidHeightPercent(this.worldObj.getBlockMetadata(x, y, z)));
                        any = true;
                    }
                    if (level >= 1.0F) {
                        break;
                    }
                }
            }
            if (!any || level < 1.0F) {
                return y + level;
            }
            y++;
        }
    }

    // ------------------------------------------------------------------ the server's position on other clients

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps) {
        if (simulated()) {
            double dx = x - this.posX;
            double dy = y - this.posY;
            double dz = z - this.posZ;
            // The rider's client moves the boat; it only follows the server when far off
            if (dx * dx + dy * dy + dz * dz <= 1.0D) {
                return;
            }
        }
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYaw = yaw;
        this.lerpSteps = 10;
    }

    @Override
    public void setVelocity(double x, double y, double z) {
        if (!simulated()) {
            this.motionX = x;
            this.motionY = y;
            this.motionZ = z;
        } else if (Math.abs(y - this.motionY) >= 0.5D) {
            // The rider's client moves it, but a bubble column's throw up or drag down comes from the server
            this.motionY = y;
        }
    }

    private void lerp() {
        if (this.lerpSteps <= 0) {
            return;
        }
        double x = this.posX + (this.lerpX - this.posX) / this.lerpSteps;
        double y = this.posY + (this.lerpY - this.posY) / this.lerpSteps;
        double z = this.posZ + (this.lerpZ - this.posZ) / this.lerpSteps;
        double dyaw = MathHelper.wrapAngleTo180_double(this.lerpYaw - this.rotationYaw);
        this.rotationYaw = (float) (this.rotationYaw + dyaw / this.lerpSteps);
        this.lerpSteps--;
        setPosition(x, y, z);
        setRotation(this.rotationYaw, this.rotationPitch);
    }

    // ------------------------------------------------------------------ saving

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setString("Type", TYPES[this.type]);
        tag.setBoolean("Chest", this.chest);
        if (this.chest) {
            NBTTagList list = new NBTTagList();
            for (int i = 0; i < this.items.length; i++) {
                if (this.items[i] != null) {
                    NBTTagCompound c = new NBTTagCompound();
                    c.setByte("Slot", (byte) i);
                    this.items[i].writeToNBT(c);
                    list.appendTag(c);
                }
            }
            tag.setTag("Items", list);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        String t = tag.getString("Type");
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equals(t)) {
                this.type = i;
            }
        }
        this.chest = tag.getBoolean("Chest");
        NBTTagList list = tag.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound c = list.getCompoundTagAt(i);
            int slot = c.getByte("Slot") & 255;
            if (slot < this.items.length) {
                this.items[slot] = ItemStack.loadItemStackFromNBT(c);
            }
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buf) {
        buf.writeByte(this.type);
        buf.writeBoolean(this.chest);
    }

    @Override
    public void readSpawnData(ByteBuf buf) {
        this.type = buf.readByte();
        this.chest = buf.readBoolean();
    }

    /**
     * Lit as at the top of the hull: vanilla takes the light two thirds up the entity, which for a boat afloat is
     * the water block, darker by the water's opacity.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partial) {
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        if (!this.worldObj.blockExists(x, 0, z)) {
            return 0;
        }
        return this.worldObj.getLightBrightnessForSkyBlocks(x, MathHelper.floor_double(this.boundingBox.maxY), z, 0);
    }

    @Override
    public float getBrightness(float partial) {
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        if (!this.worldObj.blockExists(x, 0, z)) {
            return 0.0F;
        }
        return this.worldObj.getLightBrightness(x, MathHelper.floor_double(this.boundingBox.maxY), z);
    }

    @Override
    public float getShadowSize() {
        return 0.0F;
    }

    // ------------------------------------------------------------------ the chest

    @Override
    public int getSizeInventory() {
        return this.chest ? this.items.length : 0;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack s = this.items[slot];
        if (s == null) {
            return null;
        }
        if (s.stackSize <= count) {
            this.items[slot] = null;
            return s;
        }
        return s.splitStack(count);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack s = this.items[slot];
        this.items[slot] = null;
        return s;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.items[slot] = stack;
    }

    @Override
    public String getInventoryName() {
        ItemStack item = itemOf(this.type, this.chest);
        return item == null ? "container.chest" : item.getDisplayName();
    }

    @Override
    public boolean hasCustomInventoryName() {
        return true;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return !this.isDead && player.getDistanceSqToEntity(this) <= 64.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

}
