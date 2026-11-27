package com.futureold.worldgen.guava;

import java.util.ArrayList;
import java.util.List;

/** Shim of Guava 19's {@code Lists.cartesianProduct} (1.7.10 has 17): every list of one value of each list, in order. */
public final class CartesianProduct {

    private CartesianProduct() {}

    @SuppressWarnings("unchecked")
    public static <B> List<List<B>> of(final List<? extends List<? extends B>> lists) {
        List<List<B>> out = new ArrayList<>();
        out.add(new ArrayList<>());
        for (List<? extends B> values : lists) {
            List<List<B>> next = new ArrayList<>(out.size() * values.size());
            for (List<B> prefix : out) {
                for (B value : values) {
                    List<B> l = new ArrayList<>(prefix);
                    l.add(value);
                    next.add(l);
                }
            }
            out = next;
        }
        return out;
    }
}
