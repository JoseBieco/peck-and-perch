package dev.peckandperch;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Spec §3: Husbandry advancements; their criterion is {@code minecraft:impossible}, so only this code grants them. */
public final class ModAdvancements {

    public static final Identifier HOME_SWEET_HOME = Constants.id("husbandry/home_sweet_home");
    public static final Identifier WHICH_CAME_FIRST = Constants.id("husbandry/which_came_first");
    public static final Identifier COCK_A_DOODLE_DOO = Constants.id("husbandry/cock_a_doodle_doo");
    /** Who sees a hen lay or a chick hatch. */
    public static final Identifier MODEL_COOP = Constants.id("husbandry/model_coop");

    public static final double NEST_RADIUS = 16;
    /** Spec §6: the crow counts for players within 32 blocks. */
    public static final double CROW_RADIUS = 32;
    private static final String CRITERION = "triggered";

    private ModAdvancements() {
    }

    public static void awardNearby(ServerLevel level, Vec3 pos, double radius, Identifier id) {
        AdvancementHolder advancement = level.getServer().getAdvancements().get(id);
        if (advancement == null) {
            return; // a datapack removed it
        }
        for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(pos) <= radius * radius)) {
            player.getAdvancements().award(advancement, CRITERION);
        }
    }

    public static void award(ServerPlayer player, Identifier id) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, CRITERION);
        }
    }

    public static boolean isDone(ServerPlayer player, Identifier id) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
}
