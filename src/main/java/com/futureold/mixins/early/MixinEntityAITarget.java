package com.futureold.mixins.early;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.EnumDifficulty;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla's target goals with 26.3's LivingEntity.canAttack: no player in peaceful, neither taken (isSuitableTarget)
 * nor kept (TargetGoal.canContinueToUse). 1.7.10's pick one and hit it for nothing: an iron golem defending its
 * village, a wolf, a spider by day.
 */
@Mixin(EntityAITarget.class)
public abstract class MixinEntityAITarget {

    @Shadow
    protected EntityCreature taskOwner;

    private static boolean futureold$peacefulPlayer(EntityLivingBase target) {
        return target instanceof EntityPlayer && target.worldObj.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    @Inject(method = "isSuitableTarget", at = @At("HEAD"), cancellable = true)
    private void futureold$peaceful(EntityLivingBase target, boolean includeInvincibles,
        CallbackInfoReturnable<Boolean> cir) {
        if (futureold$peacefulPlayer(target)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueExecuting", at = @At("HEAD"), cancellable = true)
    private void futureold$peacefulKept(CallbackInfoReturnable<Boolean> cir) {
        if (futureold$peacefulPlayer(this.taskOwner.getAttackTarget())) {
            cir.setReturnValue(false);
        }
    }
}
