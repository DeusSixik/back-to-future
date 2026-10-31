package com.futureold.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import com.futureold.entity.EntityModBoat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * A boat, raft or chest boat: set where the player looks (on water or ground), facing as the player (26.3's
 * BoatItem).
 */
public class ItemModBoat extends Item {

    private final int type;
    private final boolean chest;

    public ItemModBoat(int type, boolean chest) {
        this.type = type;
        this.chest = chest;
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }
        // Not into an entity in the way
        Vec3 look = player.getLook(1.0F);
        AxisAlignedBB reach = player.boundingBox.addCoord(look.xCoord * 5, look.yCoord * 5, look.zCoord * 5)
            .expand(1, 1, 1);
        for (Object o : world.getEntitiesWithinAABBExcludingEntity(player, reach)) {
            Entity e = (Entity) o;
            if (e.canBeCollidedWith()) {
                float r = e.getCollisionBorderSize();
                if (e.boundingBox.expand(r, r, r)
                    .isVecInside(
                        Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ))) {
                    return stack;
                }
            }
        }
        EntityModBoat boat = new EntityModBoat(
            world,
            hit.hitVec.xCoord,
            hit.hitVec.yCoord,
            hit.hitVec.zCoord,
            player.rotationYaw,
            this.type,
            this.chest);
        if (!world.getCollidingBoundingBoxes(boat, boat.boundingBox.expand(-0.1D, -0.1D, -0.1D))
            .isEmpty()) {
            return stack;
        }
        if (!world.isRemote) {
            world.spawnEntityInWorld(boat);
        }
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        return stack;
    }

    /** Turns vanilla's boats, as they come into a world (placed, loaded), into the mod's oak boat. */
    public static final class Replacer {

        private final List<EntityBoat> replaced = new ArrayList<>();

        /** The vanilla boat is taken away; the oak boat comes at the end of the tick. */
        @SubscribeEvent
        public void onJoin(EntityJoinWorldEvent event) {
            if (!event.world.isRemote && event.entity.getClass() == EntityBoat.class) {
                event.setCanceled(true);
                this.replaced.add((EntityBoat) event.entity);
            }
        }

        @SubscribeEvent
        public void onWorldTick(TickEvent.WorldTickEvent event) {
            if (event.phase != TickEvent.Phase.END || this.replaced.isEmpty()) {
                return;
            }
            for (EntityBoat old : new ArrayList<>(this.replaced)) {
                if (old.worldObj == event.world) {
                    this.replaced.remove(old);
                    event.world.spawnEntityInWorld(
                        new EntityModBoat(
                            event.world,
                            old.posX,
                            old.boundingBox.minY,
                            old.posZ,
                            old.rotationYaw,
                            0,
                            false));
                }
            }
        }
    }

}
