package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityEnderman;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.EntityEndermite;
import com.futureold.entity.Endermites;

/**
 * Enderman's NearestAttackableTargetGoal of endermites (entity/Endermites) when it has no player to attack; it
 * screams at it, as 26.3's setTarget makes it creepy.
 */
@Mixin(EntityEnderman.class)
public abstract class MixinEntityEnderman {

    @Inject(method = "findPlayerToAttack", at = @At("RETURN"), cancellable = true)
    private void futureold$endermite(CallbackInfoReturnable<Entity> cir) {
        if (cir.getReturnValue() == null) {
            EntityEnderman enderman = (EntityEnderman) (Object) this;
            EntityEndermite endermite = Endermites.target(enderman);
            if (endermite != null) {
                enderman.setScreaming(true);
                cir.setReturnValue(endermite);
            }
        }
    }
}
