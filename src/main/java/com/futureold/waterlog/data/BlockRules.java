package com.futureold.waterlog.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The allowed and the excluded block patterns of the config; the blacklist wins. */
public final class BlockRules {

    private final List<BlockPattern> allowed;
    private final List<BlockPattern> excluded;
    private final List<String> errors;

    private BlockRules(List<BlockPattern> allowed, List<BlockPattern> excluded, List<String> errors) {
        this.allowed = allowed;
        this.excluded = excluded;
        this.errors = errors;
    }

    /** Parses both lists; malformed entries are skipped and reported by {@link #errors()}. Blank lines are ignored. */
    public static BlockRules parse(Iterable<String> allowed, Iterable<String> excluded) {
        List<String> errors = new ArrayList<>();
        return new BlockRules(parseList(allowed, errors), parseList(excluded, errors), errors);
    }

    private static List<BlockPattern> parseList(Iterable<String> entries, List<String> errors) {
        List<BlockPattern> out = new ArrayList<>();
        for (String entry : entries) {
            if (entry == null || entry.trim()
                .isEmpty()
                || entry.trim()
                    .startsWith("#")) {
                continue;
            }
            try {
                out.add(BlockPattern.parse(entry));
            } catch (IllegalArgumentException e) {
                errors.add(e.getMessage());
            }
        }
        return out;
    }

    /** The metadata values (bit per value) of the block that may be waterlogged. */
    public int metaMask(String modid, String name) {
        int mask = 0;
        for (BlockPattern p : this.allowed) {
            mask |= p.metaMask(modid, name);
        }
        return mask == 0 ? 0 : mask & ~excludedMask(modid, name);
    }

    /** The metadata values of the block that the blacklist excludes. */
    public int excludedMask(String modid, String name) {
        int mask = 0;
        for (BlockPattern p : this.excluded) {
            mask |= p.metaMask(modid, name);
        }
        return mask;
    }

    public List<String> errors() {
        return Collections.unmodifiableList(this.errors);
    }
}
