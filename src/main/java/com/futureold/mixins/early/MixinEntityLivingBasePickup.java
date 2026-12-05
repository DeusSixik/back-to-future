package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.advancement.AdvancementEvents;

/** thrown_item_picked_up_by_entity (advancement/): a mob picks up an item a player threw (LivingEntity.take). */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBasePickup {

    @Inject(method = "onItemPickup", at = @At("HEAD"))
    private void futureold$pickedUp(Entity item, int count, CallbackInfo ci) {
        Object self = this;
        if (item instanceof EntityItem && !(self instanceof EntityPlayer)) {
            AdvancementEvents.pickedUpByMob((EntityItem) item, (Entity) self);
        }
    }
}
