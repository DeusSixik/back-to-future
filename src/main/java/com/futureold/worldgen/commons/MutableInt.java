// Shim of Commons Lang 3.5's MutableInt (1.7.10's 3.3.2 has no getAndIncrement).
package com.futureold.worldgen.commons;

public class MutableInt extends Number {

    private int value;

    public MutableInt() {}

    public MutableInt(final int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public void setValue(final int value) {
        this.value = value;
    }

    public int getAndIncrement() {
        return value++;
    }

    public int incrementAndGet() {
        return ++value;
    }

    public void increment() {
        value++;
    }

    public void add(final int operand) {
        value += operand;
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public long longValue() {
        return value;
    }

    @Override
    public float floatValue() {
        return value;
    }

    @Override
    public double doubleValue() {
        return value;
    }
}
