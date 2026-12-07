package com.futureold.mixins.early;

import net.minecraft.world.gen.structure.MapGenVillage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The villages' grid: spacing and separation in chunks (command/StructureLocators). */
@Mixin(MapGenVillage.class)
public interface AccessorMapGenVillage {

    @Accessor("field_82665_g")
    int futureold$spacing();

    @Accessor("field_82666_h")
    int futureold$separation();
}
