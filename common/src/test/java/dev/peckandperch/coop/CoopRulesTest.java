package dev.peckandperch.coop;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoopRulesTest {

    @Test
    void feederFillAndComparator() {
        assertEquals(0, FeederRules.fillLevel(0));
        assertEquals(1, FeederRules.fillLevel(1));
        assertEquals(3, FeederRules.fillLevel(FeederRules.CAPACITY));
        assertEquals(0, FeederRules.comparator(0));
        assertEquals(1, FeederRules.comparator(1));
        assertEquals(15, FeederRules.comparator(FeederRules.CAPACITY));
    }

    @Test
    void incubatorAcceptsOnlyFertileAndCracksInThirds() {
        assertTrue(IncubatorRules.accepts(true));
        assertFalse(IncubatorRules.accepts(false));
        assertEquals(1, IncubatorRules.crackStage(0));
        assertEquals(1, IncubatorRules.crackStage(IncubatorRules.HATCH_TICKS / 3 - 1));
        assertEquals(2, IncubatorRules.crackStage(IncubatorRules.HATCH_TICKS / 3));
        assertEquals(3, IncubatorRules.crackStage(IncubatorRules.HATCH_TICKS * 2 / 3));
        assertEquals(3, IncubatorRules.crackStage(IncubatorRules.HATCH_TICKS - 1));
        assertEquals(24000, IncubatorRules.HATCH_TICKS);
        assertEquals(List.of(0, 4, 8, 11, 15), List.of(0, 1, 2, 3, 4).stream().map(IncubatorRules::comparator).toList());
    }

    private static CoopSnapshot snapshot(int hens, int roosters, int perchSeats, int nests, List<Integer> feeders, boolean roosterRequired) {
        return new CoopSnapshot(hens, roosters, 0, 0, 0, perchSeats, nests, 0, 0, 0, List.of(), List.of(), feeders, 0, roosterRequired, 0, 0);
    }

    @Test
    void emptyPagesAreLeftOut() {
        assertEquals(List.of(CoopReport.Page.SUMMARY), CoopReport.pages(snapshot(0, 0, 0, 0, List.of(), true)));
        assertEquals(List.of(CoopReport.Page.SUMMARY, CoopReport.Page.FLOCK, CoopReport.Page.NESTS, CoopReport.Page.EQUIPMENT),
                CoopReport.pages(snapshot(2, 1, 3, 1, List.of(10), true)));
    }

    @Test
    void checklistNeedsNestPerchRoomFedFeederAndRoosterWhenRequired() {
        assertTrue(CoopReport.complete(snapshot(2, 1, 3, 1, List.of(10), true)));
        assertFalse(CoopReport.complete(snapshot(3, 1, 3, 1, List.of(10), true)), "4 adults, 3 seats");
        assertFalse(CoopReport.complete(snapshot(2, 1, 3, 1, List.of(0), true)), "feeder without seeds");
        assertFalse(CoopReport.complete(snapshot(2, 0, 3, 1, List.of(10), true)), "no rooster while required");
        assertTrue(CoopReport.complete(snapshot(2, 0, 3, 1, List.of(10), false)), "rooster not required");
        assertEquals(3, CoopReport.checklist(snapshot(2, 0, 3, 1, List.of(10), false)).size());
    }
}
