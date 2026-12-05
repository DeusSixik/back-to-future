package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.advancement.AdvancementEvents;

/** effects_changed and levitation (advancement/): a player's effect added, changed or ended. */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBaseEffects {

    @Inject(method = "onNewPotionEffect", at = @At("TAIL"))
    private void futureold$added(PotionEffect effect, CallbackInfo ci) {
        AdvancementEvents.effectChanged((EntityLivingBase) (Object) this, effect, 0);
    }

    @Inject(method = "onChangedPotionEffect", at = @At("TAIL"))
    private void futureold$changed(PotionEffect effect, boolean reapply, CallbackInfo ci) {
        AdvancementEvents.effectChanged((EntityLivingBase) (Object) this, effect, 1);
    }

    @Inject(method = "onFinishedPotionEffect", at = @At("TAIL"))
    private void futureold$ended(PotionEffect effect, CallbackInfo ci) {
        AdvancementEvents.effectChanged((EntityLivingBase) (Object) this, effect, 2);
    }
}
