package dev.peckandperch.perch;

/** Spec §7: the three fixed seats along the perch bar, as offsets inside the block. */
public final class PerchSeats {

    public static final int COUNT = 3;
    /** Top of the bar in the block model and collision shape. */
    public static final double BAR_TOP = 13 / 16.0;
    private static final double[] ALONG = {0.2, 0.5, 0.8};

    private PerchSeats() {
    }

    /** @param barAlongX true when the block faces north or south (the bar spans the block's width) */
    public static double[] seat(boolean barAlongX, int index) {
        if (index < 0 || index >= COUNT) {
            throw new IllegalArgumentException("perch seat " + index);
        }
        return barAlongX ? new double[]{ALONG[index], BAR_TOP, 0.5} : new double[]{0.5, BAR_TOP, ALONG[index]};
    }
}
