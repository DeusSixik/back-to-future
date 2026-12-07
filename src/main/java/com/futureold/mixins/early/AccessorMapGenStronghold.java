package com.futureold.mixins.early;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.gen.structure.MapGenStronghold;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The strongholds' chunks, once the generator has placed its rings (command/StructureLocators). */
@Mixin(MapGenStronghold.class)
public interface AccessorMapGenStronghold {

    @Accessor("structureCoords")
    ChunkCoordIntPair[] futureold$coords();
}
