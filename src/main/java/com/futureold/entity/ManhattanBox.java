package com.futureold.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 26.3's BlockPos.withinBoxByManhattanDistance: the cells of a box about a place, nearest (manhattan) first. */
final class ManhattanBox {

    private static final Map<Integer, List<int[]>> CACHE = new HashMap<>();

    private ManhattanBox() {}

    /** The offsets of a box of the reach on each axis, in 26.3's order. */
    static synchronized List<int[]> offsets(int reach) {
        List<int[]> out = CACHE.get(reach);
        if (out != null) {
            return out;
        }
        out = new ArrayList<>();
        int maxDepth = reach * 3;
        for (int depth = 0; depth <= maxDepth; depth++) {
            int maxX = Math.min(reach, depth);
            for (int x = -maxX; x <= maxX; x++) {
                int maxY = Math.min(reach, depth - Math.abs(x));
                for (int y = -maxY; y <= maxY; y++) {
                    int z = depth - Math.abs(x) - Math.abs(y);
                    if (z <= reach) {
                        out.add(new int[] { x, y, z });
                        if (z != 0) {
                            out.add(new int[] { x, y, -z });
                        }
                    }
                }
            }
        }
        CACHE.put(reach, out);
        return out;
    }
}
