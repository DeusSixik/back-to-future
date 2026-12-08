package com.futureold.worldgen.nbt;

import java.util.Optional;

import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderGetter;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.logging.Logger;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.StateHolder;
import com.futureold.worldgen.world.level.block.state.properties.Property;

/** Shim of 26.3's {@code NbtUtils}: the block states of a structure template (its members are 26.3's). */
public final class NbtUtils {

    private static final Codec<ResourceKey<Block>> BLOCK_NAME_CODEC = ResourceKey.codec(Registries.BLOCK);
    private static final Logger LOGGER = LogUtils.getLogger();

    private NbtUtils() {}

    public static BlockState readBlockState(final HolderGetter<Block> blocks, final CompoundTag tag) {
        Optional<? extends Holder<Block>> blockHolder = tag.read("id", BLOCK_NAME_CODEC).flatMap(blocks::get);
        if (blockHolder.isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }

        Block block = blockHolder.get().value();
        BlockState result = block.defaultBlockState();
        Optional<CompoundTag> properties = tag.getCompound("properties");
        if (properties.isPresent()) {
            StateDefinition<Block, BlockState> definition = block.getStateDefinition();

            for (String key : properties.get().keySet()) {
                Property<?> property = definition.getProperty(key);
                if (property != null) {
                    result = setValueHelper(result, property, key, properties.get(), tag);
                }
            }
        }

        return result;
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(
        final S result, final Property<T> property, final String key, final CompoundTag properties, final CompoundTag tag
    ) {
        Optional<T> value = properties.getString(key).flatMap(property::getValue);
        if (value.isPresent()) {
            return result.setValue(property, value.get());
        }

        LOGGER.warn("Unable to read property: {} with value: {} for blockstate: {}", key, properties.get(key), tag);
        return result;
    }

    private static void writeStateProperties(final StateHolder<?, ?> state, final CompoundTag tag) {
        if (!state.isSingletonState()) {
            CompoundTag properties = new CompoundTag();
            state.getValues().forEach(value -> properties.putString(value.property().getName(), value.valueName()));
            tag.put("properties", properties);
        }
    }

    public static CompoundTag writeBlockState(final BlockState state) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        writeStateProperties(state, tag);
        return tag;
    }

    public static CompoundTag addCurrentDataVersion(final CompoundTag tag) {
        tag.putInt("DataVersion", SharedConstants.WORLD_VERSION);
        return tag;
    }
}
