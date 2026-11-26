package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code FluidState}: its fluid and amount (8 for a source). */
public final class FluidState {

    private final Fluid type;
    private final int amount;

    FluidState(Fluid type, int amount) {
        this.type = type;
        this.amount = amount;
    }

    public Fluid getType() {
        return type;
    }

    public boolean isEmpty() {
        return type == Fluids.EMPTY;
    }

    public boolean isSource() {
        return type.isSource();
    }

    public int getAmount() {
        return amount;
    }

    public boolean is(Fluid fluid) {
        return type == fluid;
    }

    /** Water of either kind: 26.3's tag minecraft:water. */
    public boolean isWater() {
        return type == Fluids.WATER || type == Fluids.FLOWING_WATER;
    }

    /** Lava of either kind: 26.3's tag minecraft:lava. */
    public boolean isLava() {
        return type == Fluids.LAVA || type == Fluids.FLOWING_LAVA;
    }

    public BlockState createLegacyBlock() {
        if (isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }
        int level = isSource() ? 0 : 8 - amount;
        return (isWater() ? Blocks.WATER : Blocks.LAVA).defaultBlockState().with("level", Integer.toString(level));
    }
}
