package com.futureold.mixins.early;

import net.minecraft.entity.boss.EntityWither;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.entity.VanillaSounds;

/**
 * WitherBoss.customServerAiStep: blocks it breaks are heard as its own (level event 1022, here
 * VanillaSounds.WITHER_BREAK_BLOCK: 1.7.10 takes 1022), not as a zombie breaking a door (1012).
 */
@Mixin(EntityWither.class)
public abstract class MixinEntityWither {

    @ModifyArg(
        method = "onLivingUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playAuxSFXAtEntity(Lnet/minecraft/entity/player/EntityPlayer;IIIII)V"),
        index = 1)
    private int futureold$breakBlock(int type) {
        return type == 1012 ? VanillaSounds.WITHER_BREAK_BLOCK : type;
    }
}
