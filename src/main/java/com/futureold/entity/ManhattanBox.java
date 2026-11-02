package com.futureold.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 26.3's BlockPos.withinBoxByManhattanDistance: the cells of a box about a place, nearest (manhattan) first. */
public final class ManhattanBox {

    private static final Map<List<Integer>, List<int[]>> CACHE = new HashMap<>();

    private ManhattanBox() {}

    /** The offsets of a box of the reach on each axis, in 26.3's order. */
    public static List<int[]> offsets(int reach) {
        return offsets(reach, reach, reach);
    }

    /** The offsets of a box of these reaches, in 26.3's order. */
    public static synchronized List<int[]> offsets(int reachX, int reachY, int reachZ) {
        List<Integer> key = java.util.Arrays.asList(reachX, reachY, reachZ);
        List<int[]> out = CACHE.get(key);
        if (out != null) {
            return out;
        }
        out = new ArrayList<>();
        int maxDepth = reachX + reachY + reachZ;
        for (int depth = 0; depth <= maxDepth; depth++) {
            int maxX = Math.min(reachX, depth);
            for (int x = -maxX; x <= maxX; x++) {
                int maxY = Math.min(reachY, depth - Math.abs(x));
                for (int y = -maxY; y <= maxY; y++) {
                    int z = depth - Math.abs(x) - Math.abs(y);
                    if (z <= reachZ) {
                        out.add(new int[] { x, y, z });
                        if (z != 0) {
                            out.add(new int[] { x, y, -z });
                        }
                    }
                }
            }
        }
        CACHE.put(key, out);
        return out;
    }
}
