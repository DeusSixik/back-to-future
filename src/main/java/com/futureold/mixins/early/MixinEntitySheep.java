package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.entity.passive.EntitySheep;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.entity.Sheeps;

/**
 * 26.3's sheep on 1.7.10's (entity/Sheeps): the wool color it spawns with is SheepColorSpawnRules' of its biome, not
 * 1.7.10's one list (getRandomFleeceColor, which its onSpawnWithEgg sets after EntityLiving's, so MixinEntityLiving's
 * variants would be overwritten). Its eyes: MixinEntityLivingBase.
 */
@Mixin(EntitySheep.class)
public abstract class MixinEntitySheep {

    @Redirect(
        method = "onSpawnWithEgg",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/passive/EntitySheep;getRandomFleeceColor(Ljava/util/Random;)I"))
    private int futureold$spawnColor(Random random) {
        return Sheeps.spawnColor((EntitySheep) (Object) this);
    }
}
