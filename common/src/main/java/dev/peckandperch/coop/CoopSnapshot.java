package dev.peckandperch.coop;

import java.util.List;

/**
 * Extras §4.4: what the coop notebook shows, gathered on the server from a 24×12×24 box around
 * the board. Plain values only, so the report can be built and tested without a world.
 */
public record CoopSnapshot(int hens, int roosters, int chicks, int broody, int perchUsed, int perchSeats,
                           int nests, int fertile, int infertile, int rotten, List<Integer> broods,
                           List<Incubator> incubators, List<Integer> feeders, int foxes, boolean roosterRequired,
                           int doors, int doorsOpen) {

    /** One incubator: eggs inside, progress of its most advanced egg (0–100) and whether it is warm. */
    public record Incubator(int eggs, int percent, boolean heated) {
    }

    public int adults() {
        return hens + roosters;
    }
}
