package dev.peckandperch.platform.services;

/** The single abstraction point between loaders (registration, attachments and events get added here). */
public interface IPlatformHelper {

    String getPlatformName();
}
