// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;

public interface StructureProcessorType {
   Codec<StructureProcessor> SINGLE_CODEC = BuiltInRegistries.STRUCTURE_PROCESSOR.byNameCodec().dispatch("processor_type", StructureProcessor::codec, c -> c);
   Codec<StructureProcessorList> LIST_OBJECT_CODEC = SINGLE_CODEC.listOf().xmap(StructureProcessorList::new, StructureProcessorList::list);
   Codec<StructureProcessorList> DIRECT_CODEC = Codec.withAlternative(LIST_OBJECT_CODEC.fieldOf("processors").codec(), LIST_OBJECT_CODEC);
   Codec<Holder<StructureProcessorList>> LIST_CODEC = RegistryCodecs.holder(Registries.PROCESSOR_LIST, DIRECT_CODEC);
}
