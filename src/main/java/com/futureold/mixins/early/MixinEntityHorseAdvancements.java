package com.futureold.mixins.early;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.advancement.Triggers;

/** tame_animal (advancement/): a horse, donkey or mule tamed (AbstractHorse.tameWithName; the llama's own). */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorseAdvancements {

    @Inject(method = "setTamedBy", at = @At("TAIL"))
    private void futureold$tamed(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (!player.worldObj.isRemote) {
            Triggers.entity(player, "tame_animal", "entity", (EntityHorse) (Object) this);
        }
    }
}
