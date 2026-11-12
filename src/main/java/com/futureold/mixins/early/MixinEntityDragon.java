package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.FutureOld;
import com.futureold.entity.DragonFight;
import com.futureold.entity.EntityDragonFireball;

/**
 * DragonStrafePlayerPhase's fireball: 1.7.10's dragon has no phases, so while it flies at a player (its target) within
 * 64 blocks whom it sees, its charge grows by one a tick (else falls), and at 5 with the player within 10 degrees of
 * where it faces it shoots a dragon fireball from its head at them (its sound), then looks for a new target (as 26.3
 * goes back to its holding pattern). A player in creative is no target (26.3's TargetingConditions.forCombat): it
 * neither flies at nor shoots one. Its death is 26.3's (entity/DragonFight.tickDeath).
 */
@Mixin(EntityDragon.class)
public abstract class MixinEntityDragon {

    @Shadow
    private Entity target;
    @Shadow
    public boolean forceNewTarget;
    @Shadow
    public EntityDragonPart dragonPartHead;

    @Shadow
    public double targetX;
    @Shadow
    public double targetY;
    @Shadow
    public double targetZ;

    @Unique
    private int futureold$fireballCharge;

    @Unique
    private static boolean futureold$untargetable(Entity e) {
        return e instanceof EntityPlayer && ((EntityPlayer) e).capabilities.disableDamage;
    }

    /** A player in creative picked: a point about 0, 0 instead (setNewTarget's other way). */
    @Inject(method = "setNewTarget", at = @At("RETURN"))
    private void futureold$noCreativeTarget(CallbackInfo ci) {
        if (!futureold$untargetable(this.target)) {
            return;
        }
        EntityDragon dragon = (EntityDragon) (Object) this;
        double d;
        do {
            this.targetX = dragon.getRNG()
                .nextFloat() * 120.0F - 60.0F;
            this.targetY = 70.0F + dragon.getRNG()
                .nextFloat() * 50.0F;
            this.targetZ = dragon.getRNG()
                .nextFloat() * 120.0F - 60.0F;
            double dx = dragon.posX - this.targetX, dy = dragon.posY - this.targetY, dz = dragon.posZ - this.targetZ;
            d = dx * dx + dy * dy + dz * dz;
        } while (d <= 100.0D);
        this.target = null;
    }

    /** EnderDragon.tickDeath (entity/DragonFight). */
    @Inject(method = "onDeathUpdate", at = @At("HEAD"), cancellable = true)
    private void futureold$death(CallbackInfo ci) {
        DragonFight.tickDeath((EntityDragon) (Object) this);
        ci.cancel();
    }

    @Inject(method = "onLivingUpdate", at = @At("TAIL"))
    private void futureold$strafe(CallbackInfo ci) {
        EntityDragon dragon = (EntityDragon) (Object) this;
        if (dragon.worldObj.isRemote || dragon.getHealth() <= 0.0F) {
            return;
        }
        if (futureold$untargetable(this.target)) {
            // a target gone creative is dropped (forCombat no longer holds)
            this.forceNewTarget = true;
        }
        if (!(this.target instanceof EntityPlayer) || futureold$untargetable(this.target)
            || this.target.getDistanceSqToEntity(dragon) >= 4096.0D
            || !dragon.canEntityBeSeen(this.target)) {
            if (this.futureold$fireballCharge > 0) {
                this.futureold$fireballCharge--;
            }
            return;
        }
        Entity t = this.target;
        this.futureold$fireballCharge++;
        double ax = t.posX - dragon.posX;
        double az = t.posZ - dragon.posZ;
        double al = Math.sqrt(ax * ax + az * az);
        float yaw = dragon.rotationYaw * (float) Math.PI / 180.0F;
        double dot = al < 1.0E-4D ? 0.0D : (MathHelper.sin(yaw) * ax - MathHelper.cos(yaw) * az) / al;
        float angle = (float) (Math.acos(dot) * 180.0D / Math.PI) + 0.5F;
        if (this.futureold$fireballCharge < 5 || angle < 0.0F || angle >= 10.0F) {
            return;
        }
        Vec3 view = dragon.getLook(1.0F);
        double sx = this.dragonPartHead.posX - view.xCoord;
        double sy = this.dragonPartHead.posY + this.dragonPartHead.height * 0.5D + 0.5D;
        double sz = this.dragonPartHead.posZ - view.zCoord;
        double dx = t.posX - sx;
        double dy = t.boundingBox.minY + t.height * 0.5D - sy;
        double dz = t.posZ - sz;
        dragon.worldObj.playSoundEffect(
            dragon.posX,
            dragon.posY,
            dragon.posZ,
            FutureOld.MOD_ID + ":entity.ender_dragon.shoot",
            10.0F,
            (dragon.getRNG()
                .nextFloat()
                - dragon.getRNG()
                    .nextFloat())
                * 0.2F + 1.0F);
        dragon.worldObj.spawnEntityInWorld(new EntityDragonFireball(dragon.worldObj, dragon, sx, sy, sz, dx, dy, dz));
        this.futureold$fireballCharge = 0;
        this.forceNewTarget = true;
    }
}
