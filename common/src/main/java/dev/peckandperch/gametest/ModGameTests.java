package dev.peckandperch.gametest;

import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.function.Consumer;

/**
 * Registers the GameTest functions; each one has a matching
 * {@code data/peckandperch/test_instance/<name>.json} using the {@code flat_11x4x11} structure.
 */
public final class ModGameTests {

    private ModGameTests() {
    }

    public static void init() {
        NestGameTests.register();
        LayingGameTests.register();
        InteractionGameTests.register();
        SexGameTests.register();
        BroodingGameTests.register();
        ForageGameTests.register();
        PerchGameTests.register();
        FlockGameTests.register();
        RoosterGameTests.register();
        AdvancementGameTests.register();
        PerformanceGameTests.register();
        BreedingGameTests.register();
        EggGameTests.register();
        PredatorGameTests.register();
        BasketGameTests.register();
        CoopGameTests.register();
        CoopDoorGameTests.register();
    }

    static void test(String name, Consumer<GameTestHelper> function) {
        Services.PLATFORM.register(BuiltInRegistries.TEST_FUNCTION, name, () -> function);
    }
}
