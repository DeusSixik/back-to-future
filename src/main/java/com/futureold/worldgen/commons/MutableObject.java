// Shim of Commons Lang 3.15's MutableObject (1.7.10's 3.3.2 has no get/set).
package com.futureold.worldgen.commons;

public class MutableObject<T> implements java.util.function.Supplier<T> {

    private T value;

    public MutableObject() {}

    public MutableObject(final T value) {
        this.value = value;
    }

    @Override
    public T get() {
        return value;
    }

    public T getValue() {
        return value;
    }

    public void set(final T value) {
        this.value = value;
    }

    public void setValue(final T value) {
        this.value = value;
    }
}
