package com.futureold.worldgen.world.level.material;

import java.util.Map;

/** Shim of 26.3's {@code Fluids}, and the fluid state of a block state (its block, level and waterlogged). */
public final class Fluids {

    public static final Fluid EMPTY = new Fluid("empty", false);
    public static final Fluid FLOWING_WATER = new Fluid("flowing_water", false);
    public static final Fluid WATER = new Fluid("water", true);
    public static final Fluid FLOWING_LAVA = new Fluid("flowing_lava", false);
    public static final Fluid LAVA = new Fluid("lava", true);

    private static final FluidState NONE = new FluidState(EMPTY, 0);
    private static final FluidState WATER_SOURCE = new FluidState(WATER, 8);
    private static final FluidState LAVA_SOURCE = new FluidState(LAVA, 8);

    private Fluids() {}

    /** As 26.3's LiquidBlock: level 0 is a source, 1..7 flowing (8 - level), 8+ falling (amount 8). */
    public static FluidState stateOf(String blockPath, Map<String, String> properties) {
        boolean water = blockPath.equals("water");
        if (water || blockPath.equals("lava")) {
            String level = properties.get("level");
            int l = level == null ? 0 : Integer.parseInt(level);
            if (l == 0) {
                return water ? WATER_SOURCE : LAVA_SOURCE;
            }
            return new FluidState(water ? FLOWING_WATER : FLOWING_LAVA, l >= 8 ? 8 : 8 - l);
        }
        if ("true".equals(properties.get("waterlogged")) || blockPath.equals("bubble_column") || blockPath.equals("kelp")
            || blockPath.equals("kelp_plant") || blockPath.equals("seagrass") || blockPath.equals("tall_seagrass")) {
            return WATER_SOURCE;
        }
        return NONE;
    }
}
