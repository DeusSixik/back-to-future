package com.futureold.mixins.early;

import net.minecraft.world.gen.ChunkProviderGenerate;
import net.minecraft.world.gen.structure.MapGenStronghold;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The overworld generator's stronghold: advancements find it (advancement/Structures). */
@Mixin(ChunkProviderGenerate.class)
public interface AccessorChunkProviderGenerate {

    @Accessor("strongholdGenerator")
    MapGenStronghold futureold$stronghold();
}
