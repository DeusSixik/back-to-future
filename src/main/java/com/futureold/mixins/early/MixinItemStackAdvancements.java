package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.advancement.Triggers;

/** item_durability_changed (advancement/): a player's item worn by use. */
@Mixin(ItemStack.class)
public abstract class MixinItemStackAdvancements {

    @Unique
    private int futureold$damageBefore;

    @Inject(method = "damageItem", at = @At("HEAD"))
    private void futureold$before(int amount, EntityLivingBase user, CallbackInfo ci) {
        this.futureold$damageBefore = ((ItemStack) (Object) this).getItemDamage();
    }

    @Inject(method = "damageItem", at = @At("TAIL"))
    private void futureold$after(int amount, EntityLivingBase user, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (user instanceof EntityPlayer && !user.worldObj.isRemote && self.isItemStackDamageable()) {
            int now = self.stackSize <= 0 ? self.getMaxDamage() + 1 : self.getItemDamage();
            if (now != this.futureold$damageBefore) {
                Triggers.itemDurabilityChanged((EntityPlayer) user, self, this.futureold$damageBefore, now);
            }
        }
    }
}
