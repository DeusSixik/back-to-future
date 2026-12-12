package com.futureold.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

/**
 * 26.3's fire and lava for projectiles (Entity.checkInsideBlocks along the move: BaseFireBlock.entityInside's
 * FIRE_IGNITE, igniteForSeconds(8); lava's lavaIgnite, 15 seconds): an arrow or a thrown thing through fire (soul fire
 * too) burns. 1.7.10 moves them without moveEntity, so its own check (World.func_147470_e) never sees them. The
 * blocks along this tick's move (from prevPos), in steps of a quarter block.
 * <p>
 * Not 26.3 (its FlameFeatureRenderer has only the plain flame; Bedrock's way): an entity set burning by soul fire
 * burns with the soul flame, and the flame changes with the fire it goes into next. The client keeps which fire every
 * entity was last in ({@link #entityTick}: its box, as 1.7.10's World.func_147470_e; a projectile also along its path)
 * while it burns (lava and plain fire: the plain flame); Render.renderEntityOnFire and the own player's first-person
 * fire take the soul fire's icons (mixins/early/client/MixinRenderSoulFlame, MixinItemRendererSoulFlame).
 */
public final class ProjectileFire {

    private ProjectileFire() {}

    /** Entities last in soul fire, and the client tick it was seen (client). */
    private static final java.util.Map<Entity, Long> SOUL = new java.util.WeakHashMap<>();

    /** The entity burns with the soul flame (client). */
    public static boolean soulFlame(Entity e) {
        return !SOUL.isEmpty() && SOUL.containsKey(e);
    }

    /** After the projectile's move this tick: the server sets it burning, the client learns the fire's kind. */
    public static void tick(Entity e) {
        if (e.isDead || e.isImmuneToFire()) {
            return;
        }
        double dx = e.posX - e.prevPosX, dy = e.posY - e.prevPosY, dz = e.posZ - e.prevPosZ;
        int steps = Math.max(1, MathHelper.ceiling_double_int(Math.sqrt(dx * dx + dy * dy + dz * dz) / 0.25D));
        double hw = e.width / 2.0D - 1.0E-5D, h = Math.max(1.0E-5D, e.height - 2.0E-5D);
        int seconds = 0;
        int kind = 0;
        for (int s = 0; s <= steps && seconds < 15; s++) {
            double t = (double) s / steps;
            double x = e.prevPosX + dx * t, y = e.prevPosY + dy * t + 1.0E-5D, z = e.prevPosZ + dz * t;
            int k = inside(e, AxisAlignedBB.getBoundingBox(x - hw, y, z - hw, x + hw, y + h, z + hw));
            if (k != 0) {
                kind = k;
                seconds = Math.max(seconds, k == LAVA ? 15 : 8);
            }
        }
        if (!e.worldObj.isRemote) {
            if (seconds > 0) {
                e.setFire(seconds);
            }
            return;
        }
        seen(e, kind);
    }

    /** Every entity's tick on the client (Entity.onEntityUpdate): the fire its box is in. */
    public static void entityTick(Entity e) {
        if (!e.worldObj.isRemote || e.isDead) {
            return;
        }
        int kind = e.isImmuneToFire() ? 0 : inside(e, e.boundingBox.contract(0.001D, 0.001D, 0.001D));
        seen(e, kind);
    }

    private static void seen(Entity e, int kind) {
        if (kind == 0 && SOUL.isEmpty()) {
            return;
        }
        long now = e.worldObj.getTotalWorldTime();
        if (kind == SOUL_FIRE) {
            SOUL.put(e, now);
        } else if (kind != 0) {
            SOUL.remove(e);
        } else if (!e.isBurning()) {
            // The burning flag comes from the server a tick or more after the client saw the fire
            Long seen = SOUL.get(e);
            if (seen != null && now - seen > 20L) {
                SOUL.remove(e);
            }
        }
    }

    private static final int FIRE = 1, SOUL_FIRE = 2, LAVA = 3;

    /** LAVA, SOUL_FIRE, FIRE or 0. */
    private static int inside(Entity e, AxisAlignedBB box) {
        int x0 = MathHelper.floor_double(box.minX), x1 = MathHelper.floor_double(box.maxX);
        int y0 = MathHelper.floor_double(box.minY), y1 = MathHelper.floor_double(box.maxY);
        int z0 = MathHelper.floor_double(box.minZ), z1 = MathHelper.floor_double(box.maxZ);
        int seconds = 0;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (!e.worldObj.blockExists(x, y0, z)) {
                    continue;
                }
                for (int y = y0; y <= y1; y++) {
                    Block b = e.worldObj.getBlock(x, y, z);
                    if (b.getMaterial() == Material.lava) {
                        return LAVA;
                    }
                    if (b instanceof com.futureold.block.BlockSoulFire) {
                        seconds = SOUL_FIRE;
                    } else if (seconds == 0 && (b instanceof BlockFire || b.isBurning(e.worldObj, x, y, z))) {
                        seconds = FIRE;
                    }
                }
            }
        }
        return seconds;
    }
}
