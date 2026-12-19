package dev.peckandperch.registry;

import com.mojang.serialization.Codec;
import dev.peckandperch.platform.Services;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

import java.util.function.Supplier;

public final class ModGameRules {

    /** Spec §2: eggs laid in a nest need an adult rooster within 16 blocks to be fertile. */
    public static final Supplier<GameRule<Boolean>> ROOSTER_REQUIRED = Services.PLATFORM.register(
            BuiltInRegistries.GAME_RULE, "rooster_required",
            () -> new GameRule<>(GameRuleCategory.MOBS, GameRuleType.BOOL, BooleanArgument.INSTANCE,
                    GameRuleTypeVisitor::visitBoolean, Codec.BOOL, b -> b ? 1 : 0, true, FeatureFlagSet.of()));

    private ModGameRules() {
    }

    public static void init() {
    }
}
