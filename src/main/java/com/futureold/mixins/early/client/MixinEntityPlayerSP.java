package com.futureold.mixins.early.client;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Elytra;
import com.futureold.item.ItemSpear;

/**
 * Jump pressed in the air starts gliding on elytra (LocalPlayer.aiStep): checked after the creative flight's toggle
 * (right before the horse's jump), with the jump key and the flight as they were at the start of the tick.
 */
@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP {

    @Unique
    private boolean futureold$wasJumping;
    @Unique
    private boolean futureold$wasFlying;

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void futureold$before(CallbackInfo ci) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        this.futureold$wasJumping = self.movementInput != null && self.movementInput.jump;
        this.futureold$wasFlying = self.capabilities.isFlying;
    }

    /**
     * Swift Sneak (LocalPlayer.modifyInput: the sneaking speed while moving slowly), once the movement input is read
     * (item/ModEnchantments.scaleSneakInput).
     */
    @Inject(
        method = "onLivingUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V",
            shift = At.Shift.AFTER))
    private void futureold$swiftSneak(CallbackInfo ci) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        com.futureold.item.ModEnchantments.scaleSneakInput(self, self.movementInput);
    }

    /**
     * A spear's charge neither slows its holder nor stops the sprint (26.3's spears: UseEffects(canSprint true, speed
     * multiplier 1)): onLivingUpdate's checks of the item in use (the slowdown to 0.2, the sprint's start) do not see
     * it. The charge's damage comes from the speed, which 1.7.10's slowdown kept under every threshold.
     */
    @Redirect(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isUsingItem()Z"))
    private boolean futureold$spearKeepsPace(EntityPlayerSP self) {
        if (!self.isUsingItem()) {
            return false;
        }
        ItemStack using = self.getItemInUse();
        return using == null || !(using.getItem() instanceof ItemSpear);
    }

    @Inject(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isRidingHorse()Z"))
    private void futureold$glide(CallbackInfo ci) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        Elytra.clientJump(
            self,
            this.futureold$wasJumping,
            self.movementInput.jump,
            this.futureold$wasFlying != self.capabilities.isFlying);
    }

    /**
     * A saddled nautilus and camel are ridden with 1.7.10's horse jump bar (26.3's PlayerRideableJumping): its charge, shown in
     * place of the experience bar, is sent on letting go (action 6: the dash, MixinNetHandlerPlayServer).
     */
    @Inject(method = "isRidingHorse", at = @At("HEAD"), cancellable = true)
    private void futureold$nautilusJump(
        org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        net.minecraft.entity.Entity vehicle = ((EntityPlayerSP) (Object) this).ridingEntity;
        if (vehicle instanceof com.futureold.entity.EntityModNautilus
            && ((com.futureold.entity.EntityModNautilus) vehicle).canJump()) {
            cir.setReturnValue(true);
        }
        // a camel this player steers (getControlledVehicle), able to dash
        if (vehicle instanceof com.futureold.entity.EntityCamel
            && ((com.futureold.entity.EntityCamel) vehicle).getControllingPassenger() == (Object) this
            && ((com.futureold.entity.EntityCamel) vehicle).canJump()) {
            cir.setReturnValue(true);
        }
    }
}
