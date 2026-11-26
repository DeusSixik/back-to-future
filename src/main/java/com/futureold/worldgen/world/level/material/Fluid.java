package com.futureold.worldgen.world.level.material;

/** Shim of 26.3's {@code Fluid}: empty, water or lava, still or flowing. */
public final class Fluid {

    private final String name;
    private final boolean source;

    Fluid(String name, boolean source) {
        this.name = name;
        this.source = source;
    }

    public String name() {
        return name;
    }

    public boolean isSource() {
        return source;
    }

    @Override
    public String toString() {
        return "Fluid{" + name + "}";
    }
}
