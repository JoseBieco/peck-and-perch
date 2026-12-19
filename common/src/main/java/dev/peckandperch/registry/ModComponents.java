package dev.peckandperch.registry;

import dev.peckandperch.platform.Services;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;

import java.util.function.Supplier;

public final class ModComponents {

    /** Spec §3: marks a vanilla egg as fertile; no new item. */
    public static final Supplier<DataComponentType<Unit>> FERTILE = Services.PLATFORM.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, "fertile",
            () -> DataComponentType.<Unit>builder().persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC).build());

    private ModComponents() {
    }

    public static void init() {
    }
}
