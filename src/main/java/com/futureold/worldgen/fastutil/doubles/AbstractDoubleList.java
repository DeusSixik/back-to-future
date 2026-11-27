// Shim of fastutil: the few methods the ported classes call, over java.util.
package com.futureold.worldgen.fastutil.doubles;

import java.util.AbstractList;

public abstract class AbstractDoubleList extends AbstractList<Double> implements DoubleList {

    @Override
    public abstract double getDouble(int index);

    @Override
    public Double get(int index) {
        return getDouble(index);
    }
}
