package com.futureold.worldgen.util;

import com.futureold.worldgen.annotations.Nullable;

/** Shim of 26.3's {@code ThreadingDetector}: the exception a random source throws when two threads use it. */
public final class ThreadingDetector {

    private ThreadingDetector() {}

    public static RuntimeException makeThreadingException(final String name, final @Nullable Thread threadThatFailedToAcquire) {
        return new IllegalStateException("Accessing " + name + " from multiple threads: " + Thread.currentThread()
            + (threadThatFailedToAcquire == null ? "" : " and " + threadThatFailedToAcquire));
    }
}
