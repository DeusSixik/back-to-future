// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

import java.util.IdentityHashMap;
import java.util.Map;

public class Reference2ObjectOpenHashMap<K, V> extends IdentityHashMap<K, V> {

    public Reference2ObjectOpenHashMap() {}

    public Reference2ObjectOpenHashMap(Map<? extends K, ? extends V> map) {
        super(map);
    }
}
