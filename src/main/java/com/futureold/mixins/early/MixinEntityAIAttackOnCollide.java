package com.futureold.mixins.early;

import net.minecraft.entity.ai.EntityAIAttackOnCollide;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla's melee goal as 26.3's MeleeAttackGoal:
 * <ul>
 * <li>its wait between blows (a hit once the wait of 20 ticks is over): 1.7.10's strikes while the wait is 20 or less,
 * so the moment after one blow is the next, every tick (a player's hurt time alone kept the damage apart; an iron
 * golem's arms and throw sound went each tick);</li>
 * <li>its path to the target found again every 4 to 10 ticks (more far off, 15 more when none): Forge's
 * failedPathFindingPenalty adds 10 ticks each time the last path ended (or ended off the target), so a mob that has
 * caught up waits longer and longer before it follows again, crawling after a target that steps away.</li>
 * </ul>
 */
@Mixin(EntityAIAttackOnCollide.class)
public abstract class MixinEntityAIAttackOnCollide {

    /** Forge's own field (not obfuscated). */
    @Shadow(remap = false)
    private int failedPathFindingPenalty;

    @Inject(method = "updateTask", at = @At("HEAD"))
    private void futureold$noPenalty(CallbackInfo ci) {
        this.failedPathFindingPenalty = 0;
    }

    /** updateTask's {@code this.attackTick <= 20}: 26.3's {@code ticksUntilNextAttack <= 0}. */
    @ModifyConstant(method = "updateTask", constant = @Constant(intValue = 20, ordinal = 0))
    private int futureold$waitOver(int twenty) {
        return 0;
    }
}
