package com.futureold.mixins.early;

import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;
import com.futureold.entity.WolfArmor;

/**
 * The wolf's armor (entity/WolfArmor): its watcher slot, its save (26.3's body_armor_item), the armor's damage sound
 * for a hurt it took (Wolf.getHurtSound).
 */
@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf {

    @Inject(method = "entityInit", at = @At("RETURN"))
    private void futureold$armorData(CallbackInfo ci) {
        ((EntityWolf) (Object) this).getDataWatcher()
            .addObjectByDataType(WolfArmor.DATA, 5);
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void futureold$saveArmor(NBTTagCompound tag, CallbackInfo ci) {
        ItemStack armor = WolfArmor.get((EntityWolf) (Object) this);
        if (armor != null) {
            tag.setTag("body_armor_item", armor.writeToNBT(new NBTTagCompound()));
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void futureold$loadArmor(NBTTagCompound tag, CallbackInfo ci) {
        if (tag.hasKey("body_armor_item")) {
            WolfArmor.set(
                (EntityWolf) (Object) this,
                ItemStack.loadItemStackFromNBT(tag.getCompoundTag("body_armor_item")));
        }
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void futureold$armorSound(CallbackInfoReturnable<String> cir) {
        if (WolfArmor.tookHurt((EntityWolf) (Object) this)) {
            cir.setReturnValue(FutureOld.MOD_ID + ":item.wolf_armor.damage");
        }
    }
}
