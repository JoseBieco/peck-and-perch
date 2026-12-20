package dev.peckandperch.registry;

import dev.peckandperch.Constants;
import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

public final class ModSounds {

    /** Spec §6: played at volume 2, so it carries 32 blocks; players control it with the vanilla creatures slider. */
    public static final Supplier<SoundEvent> ROOSTER_CROW = Services.PLATFORM.register(BuiltInRegistries.SOUND_EVENT, "entity.rooster.crow",
            () -> SoundEvent.createVariableRangeEvent(Constants.id("entity.rooster.crow")));

    /** Extras §3.2: the vanilla chicken hurt sound, higher (pitch set in sounds.json). */
    public static final Supplier<SoundEvent> CHICKEN_ALARM = Services.PLATFORM.register(BuiltInRegistries.SOUND_EVENT, "entity.chicken.alarm",
            () -> SoundEvent.createVariableRangeEvent(Constants.id("entity.chicken.alarm")));

    private ModSounds() {
    }

    public static void init() {
    }
}
