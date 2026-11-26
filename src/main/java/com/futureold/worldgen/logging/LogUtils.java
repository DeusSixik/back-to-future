package com.futureold.worldgen.logging;

import org.apache.logging.log4j.LogManager;

/** Shim of Mojang's {@code LogUtils}. */
public final class LogUtils {

    private LogUtils() {}

    public static Logger getLogger() {
        return new Logger(LogManager.getLogger("futureold-worldgen"));
    }
}
