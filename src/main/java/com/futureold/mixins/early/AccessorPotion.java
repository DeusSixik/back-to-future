package com.futureold.mixins.early;

import net.minecraft.potion.Potion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Potion.liquidColor: 1.7.10's effects take 26.3's colors (entity/VanillaEffects). */
@Mixin(Potion.class)
public interface AccessorPotion {

    @Mutable
    @Accessor("liquidColor")
    void futureold$setLiquidColor(int color);
}
