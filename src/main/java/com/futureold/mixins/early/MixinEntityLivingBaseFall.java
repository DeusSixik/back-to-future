package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Landing with fall damage plays the block's fall sound (26.3's LivingEntity.playBlockFallSound,
 * SoundType.getFallSound; 1.7.10 played the step: block/ModSounds).
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBaseFall {

    @Redirect(
        method = "fall",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block$SoundType;getStepResourcePath()Ljava/lang/String;"))
    private String futureold$fallSound(Block.SoundType type) {
        return com.futureold.block.ModSounds.fall(type);
    }
}
