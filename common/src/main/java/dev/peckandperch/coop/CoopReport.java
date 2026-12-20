package dev.peckandperch.coop;

import java.util.ArrayList;
import java.util.List;

/** Extras §4.4: which notebook pages exist and the coop checklist. No bonus comes from it. */
public final class CoopReport {

    public enum Page { SUMMARY, FLOCK, NESTS, EQUIPMENT }

    public enum Check { NEST, PERCH, FEEDER, ROOSTER }

    public record Item(Check check, boolean done) {
    }

    private CoopReport() {
    }

    public static List<Page> pages(CoopSnapshot s) {
        List<Page> pages = new ArrayList<>(List.of(Page.SUMMARY));
        if (s.adults() + s.chicks() > 0) {
            pages.add(Page.FLOCK);
        }
        if (s.nests() > 0) {
            pages.add(Page.NESTS);
        }
        if (!s.incubators().isEmpty() || !s.feeders().isEmpty()) {
            pages.add(Page.EQUIPMENT);
        }
        return pages;
    }

    public static List<Item> checklist(CoopSnapshot s) {
        List<Item> items = new ArrayList<>();
        items.add(new Item(Check.NEST, s.nests() > 0));
        items.add(new Item(Check.PERCH, s.perchSeats() > 0 && s.perchSeats() >= s.adults()));
        items.add(new Item(Check.FEEDER, s.feeders().stream().anyMatch(seeds -> seeds > 0)));
        if (s.roosterRequired()) {
            items.add(new Item(Check.ROOSTER, s.roosters() > 0));
        }
        return items;
    }

    public static boolean complete(CoopSnapshot s) {
        return checklist(s).stream().allMatch(Item::done);
    }
}
