package com.futureold.mixins.early;

import net.minecraft.world.gen.structure.MapGenStructure;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Whether a structure starts in a chunk, the generator's own test (command/StructureLocators). */
@Mixin(MapGenStructure.class)
public interface AccessorMapGenStructure {

    @Invoker("canSpawnStructureAtCoords")
    boolean futureold$canSpawnAt(int chunkX, int chunkZ);
}
