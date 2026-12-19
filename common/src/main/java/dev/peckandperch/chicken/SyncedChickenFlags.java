package dev.peckandperch.chicken;

/**
 * Implemented by {@code ChickenSyncedDataMixin} on loaders that allow mixin-added synched entity data
 * (Fabric, Forge). NeoForge forbids it and uses data attachments instead.
 */
public interface SyncedChickenFlags {

    boolean peckandperch$getFlag(ChickenFlag flag);

    void peckandperch$setFlag(ChickenFlag flag, boolean value);
}
