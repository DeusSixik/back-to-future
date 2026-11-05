package com.futureold.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

/**
 * 26.3's firework rocket fired by a gliding player (FireworkRocketItem.use, FireworkRocketEntity stuck to an entity):
 * it holds to the player's hand and, while the player glides, pushes them along the look each tick (0.1 of the look
 * plus half the way to 1.5 times the look), on both sides, as 26.3's. It is not drawn, leaves its sparks behind, and
 * explodes at the end of its flight (10 per flight duration plus 0 to 11 ticks) or on hitting an entity, or a block
 * if it has explosions; its explosions hurt the player (5 plus 2 each) and those within 5 blocks it sees. Not saved
 * (26.3 does not save whom it is stuck to). Rockets fired otherwise stay vanilla's.
 */
public class EntityElytraRocket extends EntityFireworkRocket implements IEntityAdditionalSpawnData {

    private int life;
    private int lifetime;
    private int attachedId = -1;
    private EntityLivingBase attached;

    public EntityElytraRocket(World world) {
        super(world);
    }

    public EntityElytraRocket(World world, ItemStack stack, EntityLivingBase to) {
        super(world, to.posX, to.boundingBox.minY, to.posZ, stack);
        if (stack != null) {
            this.dataWatcher.updateObject(8, stack.copy());
        }
        this.attached = to;
        this.attachedId = to.getEntityId();
        this.lifetime = 10 * (1 + flight(stack)) + this.rand.nextInt(6) + this.rand.nextInt(7);
    }

    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityElytraRocket.class, "elytra_rocket", 15, mod, 64, 10, true);
    }

    private static int flight(ItemStack stack) {
        NBTTagCompound fireworks = fireworks(stack);
        return fireworks == null ? 0 : fireworks.getByte("Flight");
    }

    private static NBTTagCompound fireworks(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
            && stack.getTagCompound()
                .hasKey("Fireworks") ? stack.getTagCompound()
                    .getCompoundTag("Fireworks") : null;
    }

    private int explosions() {
        NBTTagCompound fireworks = fireworks(this.dataWatcher.getWatchableObjectItemStack(8));
        if (fireworks == null) {
            return 0;
        }
        NBTTagList list = fireworks.getTagList("Explosions", 10);
        return list.tagCount();
    }

    @Override
    public void onUpdate() {
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        onEntityUpdate();
        if (this.attached == null && this.attachedId >= 0) {
            Entity e = this.worldObj.getEntityByID(this.attachedId);
            if (e instanceof EntityLivingBase) {
                this.attached = (EntityLivingBase) e;
            }
        }
        if (this.attached != null) {
            EntityLivingBase to = this.attached;
            double hx = 0.0D, hz = 0.0D;
            if (Elytra.isFlying(to)) {
                Vec3 look = to.getLook(1.0F);
                to.motionX += look.xCoord * 0.1D + (look.xCoord * 1.5D - to.motionX) * 0.5D;
                to.motionY += look.yCoord * 0.1D + (look.yCoord * 1.5D - to.motionY) * 0.5D;
                to.motionZ += look.zCoord * 0.1D + (look.zCoord * 1.5D - to.motionZ) * 0.5D;
                // Entity.getHandHoldingItemAngle: half a block out to the main (right) hand's side
                float yaw = (to.rotationYaw + 80.0F) * (float) Math.PI / 180.0F;
                hx = -MathHelper.sin(yaw) * 0.5D;
                hz = MathHelper.cos(yaw) * 0.5D;
            }
            setPosition(to.posX + hx, to.boundingBox.minY, to.posZ + hz);
            this.motionX = to.motionX;
            this.motionY = to.motionY;
            this.motionZ = to.motionZ;
        }
        if (!this.worldObj.isRemote) {
            hit();
        }
        if (this.life == 0) {
            if (!this.worldObj.isRemote) {
                this.worldObj.playSoundAtEntity(this, "fireworks.launch", 3.0F, 1.0F);
            }
        }
        this.life++;
        if (this.worldObj.isRemote) {
            this.worldObj.spawnParticle(
                "fireworksSpark",
                this.posX,
                this.posY,
                this.posZ,
                this.rand.nextGaussian() * 0.05D,
                -this.motionY * 0.5D,
                this.rand.nextGaussian() * 0.05D);
        }
        if (!this.worldObj.isRemote && !this.isDead && this.life > this.lifetime) {
            explode();
        }
    }

    /** ProjectileUtil.getHitResultOnMoveVector: an entity (not the one it is stuck to) or a block on its way. */
    private void hit() {
        Vec3 from = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        Vec3 to = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        MovingObjectPosition block = this.worldObj.func_147447_a(from, to, false, true, false);
        if (block != null) {
            to = Vec3.createVectorHelper(block.hitVec.xCoord, block.hitVec.yCoord, block.hitVec.zCoord);
        }
        List<?> near = this.worldObj.getEntitiesWithinAABBExcludingEntity(
            this,
            this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ)
                .expand(1.0D, 1.0D, 1.0D));
        for (Object o : near) {
            Entity e = (Entity) o;
            if (e == this.attached || !e.canBeCollidedWith()) {
                continue;
            }
            AxisAlignedBB box = e.boundingBox.expand(0.3D, 0.3D, 0.3D);
            if (box.isVecInside(from) || box.calculateIntercept(from, to) != null) {
                explode();
                return;
            }
        }
        if (block != null && block.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && explosions() > 0) {
            explode();
        }
    }

    private void explode() {
        this.worldObj.setEntityState(this, (byte) 17);
        int n = explosions();
        if (n > 0) {
            float damage = 5.0F + n * 2;
            DamageSource source = new EntityDamageSourceIndirect("fireworks", this, this.attached).setExplosion();
            if (this.attached != null) {
                this.attached.attackEntityFrom(source, damage);
            }
            Vec3 at = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
            for (Object o : this.worldObj
                .getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(5.0D, 5.0D, 5.0D))) {
                EntityLivingBase target = (EntityLivingBase) o;
                if (target == this.attached || getDistanceSqToEntity(target) > 25.0D) {
                    continue;
                }
                boolean seen = false;
                for (int step = 0; step < 2 && !seen; step++) {
                    Vec3 aim = Vec3.createVectorHelper(
                        target.posX,
                        target.boundingBox.minY + target.height * 0.5D * step,
                        target.posZ);
                    seen = this.worldObj.func_147447_a(
                        Vec3.createVectorHelper(at.xCoord, at.yCoord, at.zCoord),
                        aim,
                        false,
                        true,
                        false) == null;
                }
                if (seen) {
                    target.attackEntityFrom(
                        source,
                        damage * (float) Math.sqrt((5.0D - getDistanceToEntity(target)) / 5.0D));
                }
            }
        }
        setDead();
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        return false;
    }

    @Override
    public void writeSpawnData(ByteBuf buf) {
        buf.writeInt(this.attachedId);
    }

    @Override
    public void readSpawnData(ByteBuf buf) {
        this.attachedId = buf.readInt();
    }
}
