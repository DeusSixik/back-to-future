package com.futureold.entity;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * The back place of a boat: 26.3's boats take two passengers, 1.7.10's entities one rider, so the second sits on
 * this unseen seat, which goes with its boat (EntityModBoat places it and its rider). It lives only while someone
 * sits on it; saved with its rider, it finds its boat again by its id ("Boat"), or is gone.
 */
public class EntityBoatSeat extends Entity {

    private static final int DATA_BOAT = 16;
    /** How long a loaded seat looks for its boat. */
    private static final int FIND_TICKS = 40;

    private EntityModBoat boat;
    private UUID boatId;
    private int looking;

    public EntityBoatSeat(World world) {
        super(world);
        setSize(0.1F, 0.1F);
        this.noClip = true;
        this.isImmuneToFire = true;
    }

    EntityBoatSeat(EntityModBoat boat) {
        this(boat.worldObj);
        this.boat = boat;
        this.boatId = boat.getUniqueID();
        this.dataWatcher.updateObject(DATA_BOAT, boat.getEntityId());
        setPosition(boat.posX, boat.posY, boat.posZ);
    }

    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityBoatSeat.class, "boat_seat", 24, mod, 80, 3, true);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DATA_BOAT, -1);
    }

    /** Its boat (the client knows it by its entity id). */
    public EntityModBoat boat() {
        if (this.worldObj.isRemote) {
            Entity e = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(DATA_BOAT));
            return e instanceof EntityModBoat ? (EntityModBoat) e : null;
        }
        return this.boat;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.worldObj.isRemote) {
            EntityModBoat b = boat();
            if (b != null) {
                b.placeSeat(this);
            }
            return;
        }
        if (this.boat == null && this.boatId != null) {
            for (Object o : this.worldObj.loadedEntityList) {
                if (o instanceof EntityModBoat && this.boatId.equals(((EntityModBoat) o).getUniqueID())) {
                    this.boat = (EntityModBoat) o;
                    this.dataWatcher.updateObject(DATA_BOAT, this.boat.getEntityId());
                    this.boat.adoptSeat(this);
                    break;
                }
            }
            if (this.boat == null && ++this.looking > FIND_TICKS) {
                leave();
                return;
            }
        }
        if (this.boat == null) {
            if (this.boatId == null) {
                leave();
            }
            return;
        }
        if (this.boat.isDead || this.riddenByEntity == null || this.boat.seat() != this) {
            leave();
            return;
        }
        this.boat.placeSeat(this);
    }

    /** Its rider gets off (beside the boat), and it is gone. */
    private void leave() {
        if (this.riddenByEntity != null) {
            Entity rider = this.riddenByEntity;
            if (this.boat != null && !this.boat.isDead) {
                this.boat.dismount(rider);
            } else {
                rider.mountEntity(null);
            }
        }
        setDead();
    }

    /** Its rider is placed by its boat. */
    @Override
    public void updateRiderPosition() {
        EntityModBoat b = boat();
        if (b != null && this.riddenByEntity != null) {
            b.placeRider(this.riddenByEntity, 1);
        }
    }

    @Override
    public double getMountedYOffset() {
        EntityModBoat b = boat();
        return b == null ? 0.0D : b.getMountedYOffset();
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        if (tag.hasKey("BoatMost")) {
            this.boatId = new UUID(tag.getLong("BoatMost"), tag.getLong("BoatLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (this.boatId != null) {
            tag.setLong("BoatMost", this.boatId.getMostSignificantBits());
            tag.setLong("BoatLeast", this.boatId.getLeastSignificantBits());
        }
    }
}
