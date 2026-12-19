package dev.peckandperch;

import dev.peckandperch.platform.Services;

/** Common entry point: every loader entrypoint calls {@link #init()}. */
public final class PeckAndPerch {

    private PeckAndPerch() {
    }

    public static void init() {
        Constants.LOG.info("Peck & Perch loaded on {}", Services.PLATFORM.getPlatformName());
    }
}
