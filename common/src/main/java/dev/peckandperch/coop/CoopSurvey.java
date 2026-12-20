package dev.peckandperch.coop;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.BroodState;
import dev.peckandperch.nest.BroodingMachine;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.perch.PerchSeats;
import dev.peckandperch.registry.ModGameRules;
import dev.peckandperch.registry.ModItems;
import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Extras §4.4: counts everything in a 24×12×24 box around a coop board. Server only, run on demand. */
public final class CoopSurvey {

    public static final int HALF_WIDTH = 12;
    public static final int HALF_HEIGHT = 6;
    // the POI manager searches a circle; this one covers the corners of the box
    private static final int POI_RADIUS = (int) Math.ceil(HALF_WIDTH * Math.sqrt(2));

    private CoopSurvey() {
    }

    public static AABB area(BlockPos board) {
        return new AABB(board).inflate(HALF_WIDTH, HALF_HEIGHT, HALF_WIDTH);
    }

    public static CoopSnapshot collect(ServerLevel level, BlockPos board) {
        AABB area = area(board);
        int hens = 0;
        int roosters = 0;
        int chicks = 0;
        int broody = 0;
        int perched = 0;
        for (Chicken chicken : level.getEntitiesOfClass(Chicken.class, area)) {
            RoosterChicken flags = (RoosterChicken) chicken;
            if (chicken.isBaby()) {
                chicks++;
            } else if (flags.peckandperch$isRooster()) {
                roosters++;
            } else {
                hens++;
            }
            broody += flags.peckandperch$isBroody() ? 1 : 0;
            perched += flags.peckandperch$isPerched() ? 1 : 0;
        }

        int nests = 0;
        int fertile = 0;
        int infertile = 0;
        int rotten = 0;
        List<Integer> broods = new ArrayList<>();
        for (BlockPos pos : find(level, board, area, ModPoiTypes.NEST)) {
            if (!(level.getBlockEntity(pos) instanceof NestBlockEntity nest)) {
                continue;
            }
            nests++;
            for (int i = 0; i < nest.getContainerSize(); i++) {
                ItemStack egg = nest.getItem(i);
                if (egg.isEmpty()) {
                    continue;
                }
                if (egg.is(ModItems.ROTTEN_EGG.get())) {
                    rotten++;
                } else if (NestBlockEntity.isFertile(egg)) {
                    fertile++;
                } else {
                    infertile++;
                }
            }
            if (nest.broodState() != BroodState.IDLE) {
                broods.add(nest.broodProgress() * 100 / BroodingMachine.HATCH_TICKS);
            }
        }

        int perchSeats = find(level, board, area, ModPoiTypes.PERCH).size() * PerchSeats.COUNT;

        List<CoopSnapshot.Incubator> incubators = new ArrayList<>();
        for (BlockPos pos : find(level, board, area, ModPoiTypes.INCUBATOR)) {
            if (level.getBlockEntity(pos) instanceof IncubatorBlockEntity incubator) {
                incubators.add(new CoopSnapshot.Incubator(incubator.eggCount(), incubator.percent(), incubator.isHeated()));
            }
        }
        List<Integer> feeders = new ArrayList<>();
        for (BlockPos pos : find(level, board, area, ModPoiTypes.FEEDER)) {
            if (level.getBlockEntity(pos) instanceof FeederBlockEntity feeder) {
                feeders.add(feeder.seeds());
            }
        }

        int doors = 0;
        int doorsOpen = 0;
        for (BlockPos pos : find(level, board, area, ModPoiTypes.COOP_DOOR)) {
            doors++;
            doorsOpen += level.getBlockState(pos).getValue(CoopDoorBlock.OPEN) ? 1 : 0;
        }

        int foxes = level.getEntitiesOfClass(Fox.class, area).size();
        boolean roosterRequired = level.getGameRules().get(ModGameRules.ROOSTER_REQUIRED.get());
        return new CoopSnapshot(hens, roosters, chicks, broody, perched, perchSeats, nests, fertile, infertile, rotten,
                broods, incubators, feeders, foxes, roosterRequired, doors, doorsOpen);
    }

    private static List<BlockPos> find(ServerLevel level, BlockPos board, AABB area, ResourceKey<PoiType> type) {
        return level.getPoiManager()
                .findAll(holder -> holder.is(type), pos -> area.contains(Vec3.atCenterOf(pos)), board, POI_RADIUS, PoiManager.Occupancy.ANY)
                .toList();
    }
}
