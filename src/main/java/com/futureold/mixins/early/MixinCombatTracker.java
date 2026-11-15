package com.futureold.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.CombatTracker;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.FallLocations;

/** The fall location of a climbable block other than the ladder and the vine (entity/FallLocations). */
@Mixin(CombatTracker.class)
public abstract class MixinCombatTracker {

    @Shadow
    @Final
    private EntityLivingBase fighter;

    @Shadow
    private String field_94551_f;

    @Inject(method = "func_94545_a", at = @At("TAIL"))
    private void futureold$fallLocation(CallbackInfo ci) {
        if (this.field_94551_f == null && this.fighter.isOnLadder()) {
            this.field_94551_f = FallLocations.of(this.fighter);
        }
    }
}
