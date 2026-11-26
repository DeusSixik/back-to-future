package com.futureold.worldgen.logging;

/** Shim of SLF4J's {@code Logger} over 1.7.10's Log4j. */
public final class Logger {

    private final org.apache.logging.log4j.Logger log;

    Logger(org.apache.logging.log4j.Logger log) {
        this.log = log;
    }

    public void error(String message, Object... args) {
        log.error(message, args);
    }

    public void warn(String message, Object... args) {
        log.warn(message, args);
    }

    public void info(String message, Object... args) {
        log.info(message, args);
    }

    public void debug(String message, Object... args) {
        log.debug(message, args);
    }

    public boolean isDebugEnabled() {
        return log.isDebugEnabled();
    }
}
