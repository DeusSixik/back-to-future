package com.futureold.mixins.early;

import net.minecraft.item.ItemDye;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.item.BoneMealSounds;

/** Bone meal used on a block: 26.3's level event 1505, its particles with item.bone_meal.use (item/BoneMealSounds). */
@Mixin(ItemDye.class)
public abstract class MixinItemDyeSounds {

    @Redirect(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playAuxSFX(IIIII)V"))
    private void futureold$grown(World world, int event, int x, int y, int z, int data) {
        BoneMealSounds.grown(world, event, x, y, z, data);
    }
}
