package com.futureold.entity.ai.brain;

import java.util.Optional;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/** 26.3's PositionTracker: where a mob looks or walks to, with EntityTracker and BlockPosTracker. */
public interface PositionTracker {

    Vec3 currentPosition();

    /** The block (x, y, z). */
    int[] currentBlockPosition();

    boolean isVisibleBy(EntityLivingBase body);

    /** An entity's place, at its eyes if asked; its block, of its eyes if asked. */
    final class EntityTracker implements PositionTracker {

        private final Entity entity;
        private final boolean trackEyeHeight;
        private final boolean targetEyeHeight;

        public EntityTracker(Entity entity, boolean trackEyeHeight) {
            this(entity, trackEyeHeight, false);
        }

        public EntityTracker(Entity entity, boolean trackEyeHeight, boolean targetEyeHeight) {
            this.entity = entity;
            this.trackEyeHeight = trackEyeHeight;
            this.targetEyeHeight = targetEyeHeight;
        }

        /** Entity.position: its feet (a player's too; the client's player stands at its eyes in 1.7.10). */
        private static double feetY(Entity e) {
            return e.boundingBox.minY;
        }

        @Override
        public Vec3 currentPosition() {
            return Vec3.createVectorHelper(
                this.entity.posX,
                feetY(this.entity) + (this.trackEyeHeight ? this.entity.getEyeHeight() : 0.0D),
                this.entity.posZ);
        }

        @Override
        public int[] currentBlockPosition() {
            double y = feetY(this.entity) + (this.targetEyeHeight ? this.entity.getEyeHeight() : 0.0D);
            return new int[] { MathHelper.floor_double(this.entity.posX), MathHelper.floor_double(y),
                MathHelper.floor_double(this.entity.posZ) };
        }

        @Override
        public boolean isVisibleBy(EntityLivingBase body) {
            if (this.entity instanceof EntityLivingBase) {
                EntityLivingBase living = (EntityLivingBase) this.entity;
                if (!living.isEntityAlive()) {
                    return false;
                }
                Optional<NearestVisibleLivingEntities> visible = ((BrainMob) body).getBrain()
                    .getMemory(Memory.NEAREST_VISIBLE_LIVING_ENTITIES);
                return visible.isPresent() && visible.get()
                    .contains(living);
            }
            return true;
        }

        public Entity getEntity() {
            return this.entity;
        }
    }

    /** A block (its middle), or a point. */
    final class BlockPosTracker implements PositionTracker {

        private final int[] blockPos;
        private final Vec3 centerPosition;

        public BlockPosTracker(int x, int y, int z) {
            this.blockPos = new int[] { x, y, z };
            this.centerPosition = Vec3.createVectorHelper(x + 0.5D, y + 0.5D, z + 0.5D);
        }

        public BlockPosTracker(Vec3 vec) {
            this.blockPos = new int[] { MathHelper.floor_double(vec.xCoord), MathHelper.floor_double(vec.yCoord),
                MathHelper.floor_double(vec.zCoord) };
            this.centerPosition = vec;
        }

        @Override
        public Vec3 currentPosition() {
            return this.centerPosition;
        }

        @Override
        public int[] currentBlockPosition() {
            return this.blockPos;
        }

        @Override
        public boolean isVisibleBy(EntityLivingBase body) {
            return true;
        }
    }
}
