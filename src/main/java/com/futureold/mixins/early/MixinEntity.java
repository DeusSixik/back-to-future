package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.BlockMilk;
import com.futureold.block.Stuck;

/**
 * Swimming in milk; a bounce off a block (its motion set once the move that hit it is done), and 26.3's
 * stuckSpeedMultiplier: the next
 * move of an entity held by a block (powder snow) is scaled, and its motion
 * dropped, like 1.7.10 does for cobwebs with fixed numbers. Picking a mob gives the mod's egg of its kind.
 */
@Mixin(Entity.class)
public abstract class MixinEntity implements Stuck {

    @Shadow
    public double motionX;
    @Shadow
    public double motionY;
    @Shadow
    public double motionZ;
    @Shadow
    public World worldObj;
    @Shadow
    public AxisAlignedBB boundingBox;
    @Shadow
    public float fallDistance;
    @Shadow
    protected boolean inWater;

    @Shadow
    public abstract void extinguish();

    @Shadow
    protected abstract void func_145780_a(int x, int y, int z, net.minecraft.block.Block block);

    /**
     * In a boat the mouse turns the rider at most 105 degrees aside from the boat, every frame (26.3's
     * onPassengerTurned): clamped once a tick only, the view went past and jumped back.
     */
    /** A sprinting entity's particles of the block under it: none of a block without terrain particles (the barrier). */
    @Redirect(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V"))
    private void futureold$sprintParticles(World world, String particle, double x, double y, double z, double vx,
        double vy, double vz) {
        if (!com.futureold.block.BlockBarrier.noTerrainParticles(particle)) {
            world.spawnParticle(particle, x, y, z, vx, vy, vz);
        }
    }

    @Inject(method = "setAngles", at = @At("TAIL"))
    private void futureold$boatTurn(float yaw, float pitch, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self.ridingEntity instanceof com.futureold.entity.EntityModBoat) {
            ((com.futureold.entity.EntityModBoat) self.ridingEntity).clampRider(self);
        } else if (self.ridingEntity instanceof com.futureold.entity.EntityBoatSeat
            && ((com.futureold.entity.EntityBoatSeat) self.ridingEntity).boat() != null) {
            ((com.futureold.entity.EntityBoatSeat) self.ridingEntity).boat()
                .clampRider(self);
        }
    }

    /** In milk as in water: swimming, its drag, no fall damage, no fire (vanilla's handleWaterMovement). */
    @Inject(method = "handleWaterMovement", at = @At("RETURN"), cancellable = true)
    private void futureold$milk(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || this.worldObj == null) {
            return;
        }
        if (this.worldObj.handleMaterialAcceleration(
            this.boundingBox.expand(0.0D, -0.4D, 0.0D)
                .contract(0.001D, 0.001D, 0.001D),
            BlockMilk.MATERIAL,
            (Entity) (Object) this)) {
            this.fallDistance = 0.0F;
            this.inWater = true;
            extinguish();
            cir.setReturnValue(true);
        }
    }

    /** Set by the block during this move (its collisions come at the end of it), used by the next move. */
    @Unique
    private boolean futureold$pending;
    @Unique
    private boolean futureold$active;
    @Unique
    private final double[] futureold$next = new double[3];
    @Unique
    private final double[] futureold$scale = new double[3];
    @Unique
    private boolean futureold$bouncing;
    @Unique
    private double futureold$bounceY;

    @Override
    public void futureold$bounce(double y) {
        this.futureold$bouncing = true;
        this.futureold$bounceY = y;
    }

    @Override
    public boolean futureold$isStuck() {
        return this.futureold$active;
    }

    @Override
    public void futureold$stick(double x, double y, double z) {
        this.futureold$pending = true;
        this.futureold$next[0] = x;
        this.futureold$next[1] = y;
        this.futureold$next[2] = z;
    }

    @ModifyVariable(method = "moveEntity", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double futureold$x(double x) {
        return this.futureold$active ? x * this.futureold$scale[0] : x;
    }

    @ModifyVariable(method = "moveEntity", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private double futureold$y(double y) {
        return this.futureold$active ? y * this.futureold$scale[1] : y;
    }

    @ModifyVariable(method = "moveEntity", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private double futureold$z(double z) {
        return this.futureold$active ? z * this.futureold$scale[2] : z;
    }

    @Inject(method = "moveEntity", at = @At("HEAD"))
    private void futureold$drop(double x, double y, double z, CallbackInfo ci) {
        if (this.futureold$active) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
        }
    }

    /** Slime's and honey's effects on what moves over them (BlockSticky.afterMove). */
    @Inject(method = "moveEntity", at = @At("RETURN"))
    private void futureold$sticky(double x, double y, double z, CallbackInfo ci) {
        com.futureold.block.BlockSticky.afterMove((Entity) (Object) this);
    }

    /**
     * 26.3's Entity.vibrationAndSoundEffectsFromBlock: a step sounds only on the ground and not while swimming. 1.7.10
     * sounds any block under the feet, so one swimming above the bottom or rubbing it walked; in water only the swim
     * sound is left (1.7.10 plays it before this). A glider on elytra makes no steps: low over the ground, or skimming
     * it in free flight (entity/Elytra.skim), it ran.
     */
    @Redirect(
        method = "moveEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;func_145780_a(IIILnet/minecraft/block/Block;)V"))
    private void futureold$stepSound(Entity self, int x, int y, int z, net.minecraft.block.Block block) {
        if (this.inWater && (!self.onGround || "swim".equals(com.grihail.modernposes.api.ModernPoses.poseName(self)))) {
            return;
        }
        if (com.futureold.entity.Elytra.isFlying(self)) {
            return;
        }
        func_145780_a(x, y, z, block);
    }

    @Inject(method = "moveEntity", at = @At("RETURN"))
    private void futureold$next(double x, double y, double z, CallbackInfo ci) {
        this.futureold$active = this.futureold$pending;
        this.futureold$pending = false;
        System.arraycopy(this.futureold$next, 0, this.futureold$scale, 0, 3);
        if (this.futureold$bouncing) {
            this.futureold$bouncing = false;
            this.motionY = this.futureold$bounceY;
        }
    }

    /** Picking a mob in creative gives the mod's egg of its kind (Mob.getPickResult), where vanilla has none. */
    @Inject(method = "getPickedResult", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$pickEgg(net.minecraft.util.MovingObjectPosition target,
        CallbackInfoReturnable<net.minecraft.item.ItemStack> cir) {
        if ((Object) this instanceof net.minecraft.entity.item.EntityEnderCrystal) {
            // EndCrystal.getPickResult
            cir.setReturnValue(com.futureold.item.ModItems.stack("end_crystal", 1));
            return;
        }
        net.minecraft.item.ItemStack egg = com.futureold.item.ItemModSpawnEgg.forEntity((Entity) (Object) this);
        if (egg != null) {
            cir.setReturnValue(egg);
        }
    }
}
