// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.ints;

import java.util.HashMap;

public class Int2ObjectOpenHashMap<V> extends HashMap<Integer, V> implements Int2ObjectMap<V> {}
