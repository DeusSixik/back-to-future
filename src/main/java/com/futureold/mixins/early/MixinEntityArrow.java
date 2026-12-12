package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Arrows;

/**
 * 26.3's arrows over 1.7.10's (entity/Arrows): the item it is picked up as (saved as "item"), the color of its
 * effects in the watcher, its effects given to what it hurts, their decay in the ground, its particles; a breeze turns
 * it back.
 */
@Mixin(EntityArrow.class)
public abstract class MixinEntityArrow extends Entity implements Arrows.Tippable {

    @Shadow
    private boolean inGround;

    @Shadow
    private int ticksInGround;

    @Unique
    private ItemStack futureold$pickup;

    /** AbstractArrow.soundEvent (null: 1.7.10's bow hit). */
    @Unique
    private String futureold$hitSound;

    /** AbstractArrow.piercingIgnoreEntityIds. */
    @Unique
    private java.util.Set<Integer> futureold$pierced;

    /** AbstractArrow.firedFromWeapon (a crossbow's). */
    @Unique
    private ItemStack futureold$weapon;

    /** AbstractArrow.piercedAndKilledEntities. */
    @Unique
    private java.util.List<Entity> futureold$killed;

    @Override
    public void futureold$setWeapon(ItemStack weapon) {
        this.futureold$weapon = weapon;
    }

    /** Whether this tick's hit hurt what it hit (for the piercing that keeps it). */
    @Unique
    private boolean futureold$hurtIt;

    public MixinEntityArrow(World world) {
        super(world);
    }

    @Override
    public ItemStack futureold$pickup() {
        if (this.futureold$pickup == null) {
            this.futureold$pickup = Arrows.defaultPickup((EntityArrow) (Object) this);
        }
        return this.futureold$pickup;
    }

    @Override
    public void futureold$setPickup(ItemStack stack) {
        this.futureold$pickup = stack;
        if (!this.worldObj.isRemote) {
            this.dataWatcher.updateObject(Arrows.COLOR_WATCHER, Arrows.color(stack));
        }
    }

    @Override
    public int futureold$color() {
        return this.dataWatcher.getWatchableObjectInt(Arrows.COLOR_WATCHER);
    }

    @Override
    public boolean futureold$inGround() {
        return this.inGround;
    }

    @Override
    public void futureold$setHitSound(String sound) {
        this.futureold$hitSound = sound;
    }

    @Override
    public void futureold$setPierceLevel(int level) {
        this.dataWatcher.updateObject(Arrows.PIERCE_WATCHER, (byte) level);
    }

    @Override
    public int futureold$pierceLevel() {
        return this.dataWatcher.getWatchableObjectByte(Arrows.PIERCE_WATCHER);
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void futureold$color(CallbackInfo ci) {
        this.dataWatcher.addObject(Arrows.COLOR_WATCHER, -1);
        this.dataWatcher.addObject(Arrows.PIERCE_WATCHER, (byte) 0);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void futureold$tickStart(CallbackInfo ci) {
        this.futureold$hurtIt = false;
    }

    /** canHitEntity: not one it has pierced (AbstractArrow.piercingIgnoreEntityIds). */
    @Redirect(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;canBeCollidedWith()Z"))
    private boolean futureold$canHit(Entity e) {
        return e.canBeCollidedWith()
            && (this.futureold$pierced == null || !this.futureold$pierced.contains(e.getEntityId()));
    }

    /**
     * onHitEntity's piercing: one that pierces remembers what it hits, and is gone (unhurt) once it has hit its level
     * plus one. The client, which hurts nothing, takes such a hit as done (it flies on as the server's does).
     */
    @Redirect(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean futureold$hit(Entity target, net.minecraft.util.DamageSource source, float damage) {
        int pierce = futureold$pierceLevel();
        if (pierce > 0) {
            if (this.futureold$pierced == null) {
                this.futureold$pierced = new java.util.HashSet<>();
            }
            if (this.futureold$pierced.size() >= pierce + 1) {
                setDead();
                return false;
            }
            this.futureold$pierced.add(target.getEntityId());
            if (this.worldObj.isRemote) {
                this.futureold$hurtIt = true;
                return true;
            }
        }
        boolean hurt = target.attackEntityFrom(source, damage);
        this.futureold$hurtIt = hurt;
        futureold$killedByArrow(target, pierce);
        return hurt;
    }

    /**
     * AbstractArrow.onHitEntity's killed_by_arrow: to a player who shot it, those a piercing one killed so far, or the
     * one a crossbow's killed (advancement/).
     */
    @Unique
    private void futureold$killedByArrow(Entity target, int pierce) {
        EntityArrow self = (EntityArrow) (Object) this;
        if (this.worldObj.isRemote || !(target instanceof net.minecraft.entity.EntityLivingBase) || target.isEntityAlive()
            || !(self.shootingEntity instanceof net.minecraft.entity.player.EntityPlayer)) {
            return;
        }
        net.minecraft.entity.player.EntityPlayer p = (net.minecraft.entity.player.EntityPlayer) self.shootingEntity;
        if (pierce > 0) {
            if (this.futureold$killed == null) {
                this.futureold$killed = new java.util.ArrayList<>();
            }
            this.futureold$killed.add(target);
            com.futureold.advancement.Triggers.killedByArrow(p, this.futureold$killed, this.futureold$weapon);
        } else if (this.futureold$weapon != null) {
            com.futureold.advancement.Triggers
                .killedByArrow(p, java.util.Collections.singletonList(target), this.futureold$weapon);
        }
    }

    /** A piercing one that hurt what it hit flies on (26.3 discards only one of pierce level 0). */
    @Redirect(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityArrow;setDead()V"))
    private void futureold$dieOnHit(EntityArrow arrow) {
        if (this.futureold$hurtIt && futureold$pierceLevel() > 0) {
            this.futureold$hurtIt = false;
            return;
        }
        arrow.setDead();
    }

    /** Its hit sound (a crossbow's), for entities and blocks. */
    @Redirect(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityArrow;playSound(Ljava/lang/String;FF)V"))
    private void futureold$hitSound(EntityArrow arrow, String sound, float volume, float pitch) {
        arrow.playSound(
            "random.bowhit".equals(sound) && this.futureold$hitSound != null ? this.futureold$hitSound : sound,
            volume,
            pitch);
    }

    /**
     * AbstractArrow.doKnockback: Punch's push across scaled by 1 - the knockback resistance (netherite's too:
     * entity/Armor), none at all when nothing is left of it.
     */
    @Redirect(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
    private void futureold$punch(Entity hit, double x, double y, double z) {
        double keep = hit instanceof EntityLivingBase
            ? Math.max(0.0D, 1.0D - com.futureold.entity.Armor.knockbackResistance((EntityLivingBase) hit))
            : 1.0D;
        if ((x * x + z * z) * keep * keep > 0.0D) {
            hit.addVelocity(x * keep, y, z * keep);
        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void futureold$tick(CallbackInfo ci) {
        if (this.worldObj.isRemote) {
            Arrows.particles((EntityArrow) (Object) this, this.inGround, this.ticksInGround);
            com.futureold.entity.ProjectileFire.tick((EntityArrow) (Object) this);
        } else {
            Arrows.decay((EntityArrow) (Object) this, this.inGround, this.ticksInGround);
            com.futureold.entity.ProjectileFire.tick((EntityArrow) (Object) this);
        }
    }

    /** doPostHurtEffects: after it counts in the hurt one (the server's part of a hit on the living). */
    @Redirect(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;setArrowCountInEntity(I)V"))
    private void futureold$hurt(EntityLivingBase target, int count) {
        target.setArrowCountInEntity(count);
        Arrows.postHurt((EntityArrow) (Object) this, target);
    }

    /**
     * Projectile.hitTargetOrDeflectSelf: an entity that deflects it (a breeze) turns it back and is not hit
     * (entity/WindCharges); the block hit before it is let go too, as the arrow flies back.
     */
    @Redirect(
        method = "onUpdate",
        at = @At(value = "NEW", target = "(Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/MovingObjectPosition;"))
    private net.minecraft.util.MovingObjectPosition futureold$deflect(Entity entity) {
        return com.futureold.entity.WindCharges.deflected(this, entity) ? null
            : new net.minecraft.util.MovingObjectPosition(entity);
    }

    /** Picked up as its item. */
    @ModifyArg(
        method = "onCollideWithPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z"))
    private ItemStack futureold$pickedUp(ItemStack plain) {
        return futureold$pickup().copy();
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void futureold$save(NBTTagCompound tag, CallbackInfo ci) {
        tag.setTag("item", futureold$pickup().writeToNBT(new NBTTagCompound()));
        tag.setByte("PierceLevel", (byte) futureold$pierceLevel());
        if (this.futureold$hitSound != null) {
            tag.setString("SoundEvent", this.futureold$hitSound);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void futureold$load(NBTTagCompound tag, CallbackInfo ci) {
        ItemStack s = tag.hasKey("item", 10) ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("item")) : null;
        futureold$setPickup(s != null ? s : Arrows.defaultPickup((EntityArrow) (Object) this));
        futureold$setPierceLevel(tag.getByte("PierceLevel"));
        this.futureold$hitSound = tag.hasKey("SoundEvent", 8) ? tag.getString("SoundEvent") : null;
    }

    /** Arrow.handleEntityEvent: the puff of its effects running out. */
    @Override
    public void handleHealthUpdate(byte id) {
        if (id == Arrows.EVENT_POTION_PUFF) {
            Arrows.puff((EntityArrow) (Object) this);
        } else {
            super.handleHealthUpdate(id);
        }
    }
}
