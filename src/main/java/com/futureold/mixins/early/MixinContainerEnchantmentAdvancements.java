package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerEnchantment;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.advancement.Triggers;

/** enchanted_item (advancement/): the item enchanted at the table and the levels it cost. */
@Mixin(ContainerEnchantment.class)
public abstract class MixinContainerEnchantmentAdvancements {

    @Inject(method = "enchantItem", at = @At("RETURN"))
    private void futureold$enchanted(EntityPlayer player, int id, CallbackInfoReturnable<Boolean> cir) {
        ContainerEnchantment self = (ContainerEnchantment) (Object) this;
        if (cir.getReturnValueZ() && !player.worldObj.isRemote) {
            Triggers.enchantedItem(player, self.tableInventory.getStackInSlot(0), self.enchantLevels[id]);
        }
    }
}
