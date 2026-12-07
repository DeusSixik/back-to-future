package com.futureold.worldgen.platform;

import java.util.LinkedHashMap;
import java.util.Map;

import com.futureold.worldgen.world.level.chunk.ChunkAccess;

/**
 * 26.3's FEATURES step over the columns of {@link Terrain26}: a chunk is done when the chunks next to it (3×3) have had
 * their features, as 26.3 holds a chunk until its neighbours' features have written into it. A column is decorated in
 * a region of its 3×3 terrain ({@link WorldGenRegion26}); decorations go one at a time (they write into neighbours),
 * terrains in any thread.
 * <p>
 * Columns are kept by last use. A column holds what its decorated neighbours wrote into it until its chunk goes into
 * the world ({@link #placed}), as 26.3 keeps a proto chunk: dropped before, it would be made again from the bare terrain
 * while its neighbours, decorated, would not write again: their trees cut at the chunk's border. So over
 * {@link #CAPACITY} the columns placed are dropped first (nothing writes into a placed chunk any more: its neighbours
 * are all decorated), and they stay known as decorated ({@link #placed}). Only over {@link #HARD_CAPACITY} (columns
 * asked for ahead and never placed) is the oldest of the others dropped, its neighbours' features in it then lost.
 */
public final class Decorations26 {

    private static final int CAPACITY = 2048;
    private static final int HARD_CAPACITY = 2 * CAPACITY;

    private final Terrain26 terrain;
    private final Object decorating = new Object();
    private final LinkedHashMap<Long, Column> columns = new LinkedHashMap<>(256, 0.75F, true);
    /** The columns whose chunk is in the world: decorated, and every neighbour of theirs too. */
    private final java.util.Set<Long> placed = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static final class Column {

        final ChunkAccess chunk;
        volatile boolean decorated;

        Column(ChunkAccess chunk) {
            this.chunk = chunk;
        }
    }

    public Decorations26(Terrain26 terrain) {
        this.terrain = terrain;
    }

    private static long key(int cx, int cz) {
        return (long) cx << 32 | cz & 0xFFFFFFFFL;
    }

    /** The chunk after FEATURES: its own and its neighbours' features in it. */
    public ChunkAccess finished(int cx, int cz) {
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                decorate(cx + dx, cz + dz);
            }
        }
        return column(cx, cz).chunk;
    }

    public Terrain26 terrain() {
        return terrain;
    }

    /** A finished chunk with the chunks next to it, as a level to read (26.3's level around a full chunk). */
    WorldGenRegion26 levelAround(int cx, int cz) {
        finished(cx, cz);
        ChunkAccess[] around = new ChunkAccess[9];
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                around[dx + 1 + (dz + 1) * 3] = column(cx + dx, cz + dz).chunk;
            }
        }
        return new WorldGenRegion26(terrain, around);
    }

    private Column column(int cx, int cz) {
        long k = key(cx, cz);
        synchronized (columns) {
            Column c = columns.get(k);
            if (c != null) {
                return c;
            }
        }
        // made outside the lock: two threads may make the same one, the first kept wins
        ChunkAccess chunk = terrain.buildTerrain(cx, cz);
        synchronized (columns) {
            Column c = columns.get(k);
            if (c == null) {
                c = new Column(chunk);
                columns.put(k, c);
                if (columns.size() > CAPACITY) {
                    trim();
                }
            }
            return c;
        }
    }

    /** Under the lock of columns: the placed ones, oldest first, down to 3/4 of CAPACITY; then the oldest over the hard cap. */
    private void trim() {
        java.util.Iterator<Map.Entry<Long, Column>> it = columns.entrySet().iterator();
        while (it.hasNext() && columns.size() > CAPACITY * 3 / 4) {
            if (placed.contains(it.next().getKey())) {
                it.remove();
            }
        }
        it = columns.entrySet().iterator();
        while (it.hasNext() && columns.size() > HARD_CAPACITY) {
            it.next();
            it.remove();
        }
    }

    /**
     * The chunk of the column is in the world (server thread, when it is assembled): nothing will write into it again,
     * its column can be dropped and is not decorated again.
     */
    public void placed(int cx, int cz) {
        placed.add(key(cx, cz));
    }

    private void decorate(int cx, int cz) {
        if (placed.contains(key(cx, cz))) {
            return;
        }
        Column c = column(cx, cz);
        if (c.decorated) {
            return;
        }
        ChunkAccess[] around = new ChunkAccess[9];
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                around[dx + 1 + (dz + 1) * 3] = dx == 0 && dz == 0 ? c.chunk : column(cx + dx, cz + dz).chunk;
            }
        }
        synchronized (decorating) {
            if (c.decorated) {
                return;
            }
            terrain.applyBiomeDecoration(new WorldGenRegion26(terrain, around), c.chunk);
            c.decorated = true;
        }
    }
}
