package com.futureold.mixins.early;

import net.minecraft.potion.Potion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** HungerMobEffect: 0.005 exhaustion a tick a level (1.7.10: 0.025). */
@Mixin(Potion.class)
public abstract class MixinPotion {

    @ModifyConstant(method = "performEffect", constant = @Constant(floatValue = 0.025F))
    private float futureold$hunger(float exhaustion) {
        return 0.005F;
    }
}
