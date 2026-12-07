// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.objects;

public interface ObjectSet<K> extends Iterable<K> {

    @Override
    ObjectIterator<K> iterator();
}
