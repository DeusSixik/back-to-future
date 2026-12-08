package com.futureold.worldgen.world.level.block.entity;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

/** Shim of 26.3's {@code JigsawBlockEntity}: what a template's jigsaw says (its members are 26.3's). */
public final class JigsawBlockEntity {

    public static final Codec<ResourceKey<StructureTemplatePool>> POOL_CODEC = ResourceKey.codec(Registries.TEMPLATE_POOL);
    public static final Identifier EMPTY_ID = Identifier.withDefaultNamespace("empty");

    private JigsawBlockEntity() {}

    public enum JointType implements StringRepresentable {
        ROLLABLE("rollable"),
        ALIGNED("aligned");

        public static final StringRepresentable.EnumCodec<JigsawBlockEntity.JointType> CODEC = StringRepresentable.fromEnum(JigsawBlockEntity.JointType::values);
        private final String name;

        JointType(final String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
