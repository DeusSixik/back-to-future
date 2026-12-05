package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.advancement.Triggers;

/** player_interacted_with_entity (advancement/): an interaction that did something, with the item as it was. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayerAdvancements {

    @Unique
    private ItemStack futureold$interactItem;

    @Inject(method = "interactWith", at = @At("HEAD"))
    private void futureold$before(Entity e, CallbackInfoReturnable<Boolean> cir) {
        ItemStack s = ((EntityPlayer) (Object) this).getCurrentEquippedItem();
        this.futureold$interactItem = s == null ? null : s.copy();
    }

    @Inject(method = "interactWith", at = @At("RETURN"))
    private void futureold$after(Entity e, CallbackInfoReturnable<Boolean> cir) {
        ItemStack s = this.futureold$interactItem;
        this.futureold$interactItem = null;
        if (cir.getReturnValueZ()) {
            Triggers.interactedWithEntity((EntityPlayer) (Object) this, s, e);
        }
    }
}
