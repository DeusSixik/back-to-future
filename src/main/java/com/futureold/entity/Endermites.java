package com.futureold.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

/**
 * Where the endermite meets 1.7.10's game: ThrownEnderpearl's 1 in 20 endermite where the thrower stood (mixin
 * EntityEnderPearl.onImpact), and the enderman's NearestAttackableTargetGoal of endermites (mixin
 * EntityEnderman.findPlayerToAttack).
 */
public final class Endermites {

    /** Enderman's follow range in 26.3 (createAttributes). */
    private static final double ENDERMAN_FOLLOW_RANGE = 64.0D;

    private Endermites() {}

    /**
     * ThrownEnderpearl.onHit, before the player is moved: 5% of the time, while monsters may spawn (the server's
     * spawn-monsters, not peaceful), an endermite at the thrower's place and look.
     */
    public static void fromPearl(World world, EntityLivingBase thrower, boolean spawnMonsters) {
        if (world.isRemote || !(thrower instanceof EntityPlayerMP)) {
            return;
        }
        if (world.rand.nextFloat() < 0.05F && spawnMonsters && world.difficultySetting != EnumDifficulty.PEACEFUL) {
            EntityEndermite endermite = new EntityEndermite(world);
            endermite.setLocationAndAngles(
                thrower.posX,
                thrower.posY,
                thrower.posZ,
                thrower.rotationYaw,
                thrower.rotationPitch);
            world.spawnEntityInWorld(endermite);
        }
    }

    /**
     * The enderman's NearestAttackableTargetGoal(Endermite, mustSee) when it has no player to attack: one check in 10
     * (the goal's random interval, its every other tick by the old AI's every tick), the nearest live endermite in its
     * box grown by 64 that it sees, within 64 of it. 1.7.10's enderman keeps a target until it is lost, so a player
     * it stares at does not take the place of an endermite it hunts (26.3's goal of players comes first).
     */
    public static EntityEndermite target(EntityEnderman enderman) {
        if (enderman.getRNG()
            .nextInt(10) != 0) {
            return null;
        }
        EntityEndermite best = null;
        double bestDist = -1.0D;
        double eyeY = enderman.posY + enderman.getEyeHeight();
        for (Object o : enderman.worldObj.getEntitiesWithinAABB(
            EntityEndermite.class,
            enderman.boundingBox.expand(ENDERMAN_FOLLOW_RANGE, ENDERMAN_FOLLOW_RANGE, ENDERMAN_FOLLOW_RANGE))) {
            EntityEndermite e = (EntityEndermite) o;
            if (!e.isEntityAlive() || e.getDistanceSqToEntity(enderman) > ENDERMAN_FOLLOW_RANGE * ENDERMAN_FOLLOW_RANGE
                || !enderman.canEntityBeSeen(e)) {
                continue;
            }
            double d = e.getDistanceSq(enderman.posX, eyeY, enderman.posZ);
            if (best == null || d < bestDist) {
                best = e;
                bestDist = d;
            }
        }
        return best;
    }
}
