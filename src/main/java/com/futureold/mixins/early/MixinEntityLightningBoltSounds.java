package com.futureold.mixins.early;

import net.minecraft.entity.effect.EntityLightningBolt;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/** LightningBolt.tick: its impact is its own sound, not an explosion's (the thunder stays). */
@Mixin(EntityLightningBolt.class)
public abstract class MixinEntityLightningBoltSounds {

    @ModifyArg(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V", ordinal = 1),
        index = 3)
    private String futureold$impact(String name) {
        return FutureOld.MOD_ID + ":entity.lightning_bolt.impact";
    }
}
