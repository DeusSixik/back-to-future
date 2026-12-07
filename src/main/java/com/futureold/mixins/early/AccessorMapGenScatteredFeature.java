package com.futureold.mixins.early;

import net.minecraft.world.gen.structure.MapGenScatteredFeature;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The temples' grid: spacing and separation in chunks (command/StructureLocators). */
@Mixin(MapGenScatteredFeature.class)
public interface AccessorMapGenScatteredFeature {

    @Accessor("maxDistanceBetweenScatteredFeatures")
    int futureold$spacing();

    @Accessor("minDistanceBetweenScatteredFeatures")
    int futureold$separation();
}
