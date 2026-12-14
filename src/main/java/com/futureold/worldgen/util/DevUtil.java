package com.futureold.worldgen.util;

import com.futureold.worldgen.logging.LogUtils;

/** Shim of 26.4's {@code DevUtil} (the IDE pauses of 26.3's {@code Util}): the members the ported classes call, without the pause. */
public final class DevUtil {
    public static boolean IS_RUNNING_IN_IDE;

    private DevUtil() {}

    public static void logAndPauseIfInIde(final String message) {
        LogUtils.getLogger().error(message);
    }

    public static void logAndPauseIfInIde(final String message, final Throwable throwable) {
        LogUtils.getLogger().error(message, throwable);
    }

    public static <T extends Throwable> T pauseInIde(final T t) {
        return t;
    }
}
