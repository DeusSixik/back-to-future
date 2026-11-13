package com.futureold.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

/**
 * 26.3's villager hiding at a bell (its brain's HIDE activity) for 1.7.10's villager, as a task of its AI over its
 * panic (entity/VillagerPanic):
 * <ul>
 * <li>ReactToBell: having heard a bell (HEARD_BELL_TIME, given by block/BlockBell within 32) and no raid there (the
 * mod has none yet), it hides;</li>
 * <li>LocateHidingPlace (32, at 1.25 times its speed modifier of 0.5, close enough at 2): with no walk, a home near
 * it (within 3, its middle within 2), else a random one within 32, is its hiding place, walked to unless it is
 * there. 26.3's homes are beds (PoiTypes.HOME); 1.7.10's villagers have none but their village's doors: a home is
 * the inside of a door of the village near (within 32);</li>
 * <li>SetHiddenState (15 s, close enough at 3): with a hiding place, 15 s near it (counted only there) or 15 s after
 * the bell, it forgets the bell and its hiding place and goes back to its day. As 26.3, a villager with no home to
 * hide in stays hiding where it is (SetHiddenState needs a hiding place) until a bell finds it one.</li>
 * </ul>
 */
public class VillagerHide extends EntityAIBase {

    private static final int STAY_HIDDEN_TICKS = 15 * 20;
    private static final long HIDE_TIMEOUT = 300L;
    private static final int RADIUS = 32;
    private static final double SPEED = 0.5D * 1.25D;
    private static final int CLOSE_ENOUGH = 2;
    private static final int HIDDEN_CLOSE_ENOUGH = 3;

    /** HEARD_BELL_TIME of each villager. */
    private static final Map<EntityVillager, Long> HEARD = new WeakHashMap<>();

    private final EntityVillager villager;
    private int[] hidingPlace;
    private int ticksHidden;

    public VillagerHide(EntityVillager villager) {
        this.villager = villager;
        setMutexBits(1);
    }

    /** BellBlockEntity.updateEntities: it heard a bell now. */
    public static void heardBell(EntityVillager v, long time) {
        HEARD.put(v, time);
    }

    /** ReactToBell: a bell heard, no raid there. */
    @Override
    public boolean shouldExecute() {
        return HEARD.containsKey(this.villager);
    }

    @Override
    public boolean continueExecuting() {
        return HEARD.containsKey(this.villager);
    }

    /** The activity changes: its walk dropped. */
    @Override
    public void startExecuting() {
        this.villager.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void resetTask() {
        this.hidingPlace = null;
        this.ticksHidden = 0;
    }

    @Override
    public void updateTask() {
        if (setHiddenState()) {
            return;
        }
        if (this.villager.getNavigator()
            .noPath()) {
            locateHidingPlace();
        }
    }

    /** SetHiddenState; true when it is done hiding. */
    private boolean setHiddenState() {
        Long heard = HEARD.get(this.villager);
        if (this.hidingPlace == null || heard == null) {
            return false;
        }
        boolean timedOutTryingToHide = heard + HIDE_TIMEOUT <= this.villager.worldObj.getTotalWorldTime();
        if (this.ticksHidden <= STAY_HIDDEN_TICKS && !timedOutTryingToHide) {
            // BlockPos.closerThan: between its block and the place
            int dx = this.hidingPlace[0] - MathHelper.floor_double(this.villager.posX);
            int dy = this.hidingPlace[1] - MathHelper.floor_double(this.villager.posY);
            int dz = this.hidingPlace[2] - MathHelper.floor_double(this.villager.posZ);
            if (dx * dx + dy * dy + dz * dz < HIDDEN_CLOSE_ENOUGH * HIDDEN_CLOSE_ENOUGH) {
                this.ticksHidden++;
            }
            return false;
        }
        HEARD.remove(this.villager);
        this.hidingPlace = null;
        this.ticksHidden = 0;
        this.villager.getNavigator()
            .clearPathEntity();
        return true;
    }

    /** BlockPos.closerToCenterThan. */
    private boolean closerToCenter(int[] p, double dist) {
        double dx = p[0] + 0.5D - this.villager.posX;
        double dy = p[1] + 0.5D - this.villager.posY;
        double dz = p[2] + 0.5D - this.villager.posZ;
        return dx * dx + dy * dy + dz * dz < dist * dist;
    }

    /** LocateHidingPlace: a home near, else a random one within 32; walked to unless it is there. */
    @SuppressWarnings("unchecked")
    private void locateHidingPlace() {
        int x = MathHelper.floor_double(this.villager.posX);
        int y = MathHelper.floor_double(this.villager.posY);
        int z = MathHelper.floor_double(this.villager.posZ);
        if (this.villager.worldObj.villageCollectionObj == null) {
            return;
        }
        Village village = this.villager.worldObj.villageCollectionObj.findNearestVillage(x, y, z, RADIUS);
        if (village == null) {
            return;
        }
        int[] near = null;
        List<int[]> within = new ArrayList<>();
        for (VillageDoorInfo d : (List<VillageDoorInfo>) village.getVillageDoorInfoList()) {
            int[] home = { d.getInsidePosX(), d.getInsidePosY(), d.getInsidePosZ() };
            int dx = home[0] - x, dy = home[1] - y, dz = home[2] - z;
            int distSqr = dx * dx + dy * dy + dz * dz;
            if (near == null && distSqr <= (CLOSE_ENOUGH + 1) * (CLOSE_ENOUGH + 1) && closerToCenter(home, CLOSE_ENOUGH)) {
                near = home;
            }
            if (distSqr <= RADIUS * RADIUS) {
                within.add(home);
            }
        }
        int[] pos = near != null ? near
            : within.isEmpty() ? null
                : within.get(
                    this.villager.getRNG()
                        .nextInt(within.size()));
        if (pos == null) {
            return;
        }
        this.hidingPlace = pos;
        if (!closerToCenter(pos, CLOSE_ENOUGH)) {
            this.villager.getNavigator()
                .tryMoveToXYZ(pos[0] + 0.5D, pos[1], pos[2] + 0.5D, SPEED);
        }
    }
}
