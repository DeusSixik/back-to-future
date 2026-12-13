package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EquipSounds;

/**
 * The equip sounds of 26.3 (entity/EquipSounds) where 1.7.10's server finds a slot changed to send it to the clients
 * (EntityLivingBase.onUpdate compares each slot with the copy it keeps), not in the entity's first update: what it
 * wears when it comes into the world (loaded, spawned, a player joining or respawning) is no change, as 26.3's
 * firstTick.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBaseEquipSounds {

    @Unique
    private boolean futureold$equipSeen;

    @Redirect(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;areItemStacksEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z"))
    private boolean futureold$changed(ItemStack now, ItemStack before) {
        boolean equal = ItemStack.areItemStacksEqual(now, before);
        if (!equal && now != null && this.futureold$equipSeen) {
            EntityLivingBase self = (EntityLivingBase) (Object) this;
            for (int slot = 0; slot < 5; slot++) {
                if (self.getEquipmentInSlot(slot) == now) {
                    EquipSounds.changed(self, slot, before, now);
                    break;
                }
            }
        }
        return equal;
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void futureold$seen(CallbackInfo ci) {
        if (!((EntityLivingBase) (Object) this).worldObj.isRemote) {
            this.futureold$equipSeen = true;
        }
    }
}
