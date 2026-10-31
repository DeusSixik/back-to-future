package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.3's sounds of item frames (1.7.10's have none): broken, an item put in, turned, taken out. */
@Mixin(EntityItemFrame.class)
public abstract class MixinEntityItemFrame {

    private void futureold$play(String sound) {
        Entity self = (Entity) (Object) this;
        if (!self.worldObj.isRemote) {
            self.playSound("futureold:entity.item_frame." + sound, 1.0F, 1.0F);
        }
    }

    @Inject(method = "onBroken", at = @At("HEAD"))
    private void futureold$broken(Entity breaker, CallbackInfo ci) {
        futureold$play("break");
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"))
    private void futureold$hit(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        EntityItemFrame self = (EntityItemFrame) (Object) this;
        if (!self.isEntityInvulnerable() && !self.isDead && self.getDisplayedItem() != null) {
            futureold$play("remove_item");
        }
    }

    @Inject(method = "interactFirst", at = @At("HEAD"))
    private void futureold$use(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        EntityItemFrame self = (EntityItemFrame) (Object) this;
        if (self.getDisplayedItem() != null) {
            futureold$play("rotate_item");
        } else if (player.getHeldItem() != null) {
            futureold$play("add_item");
        }
    }
}
