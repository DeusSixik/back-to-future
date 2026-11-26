// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.longs;

import java.util.HashSet;

public class LongOpenHashSet extends HashSet<Long> implements LongSet {}
