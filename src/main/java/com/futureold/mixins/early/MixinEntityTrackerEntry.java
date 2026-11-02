package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.futureold.entity.ai.AiMob;

/**
 * The mod's mobs are sent to clients once they moved or turned by a step (1/32 of a block, 1/256 of a turn), not 4:
 * slow ones (the frog walks 0.02 a tick) would else move by jerks, 26.3's finer positions keeping them smooth.
 */
@Mixin(EntityTrackerEntry.class)
public abstract class MixinEntityTrackerEntry {

    @Shadow
    public Entity myEntity;

    @ModifyConstant(method = "sendLocationToAllClients", constant = @Constant(intValue = 4))
    private int futureold$finerSteps(int step) {
        return this.myEntity instanceof AiMob ? 1 : step;
    }
}
