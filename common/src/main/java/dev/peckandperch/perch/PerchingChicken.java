package dev.peckandperch.perch;

import org.jspecify.annotations.Nullable;

/** Gives other chickens' perch goals access to this chicken's claimed seat. */
public interface PerchingChicken {

    @Nullable PerchGoal peckandperch$perchGoal();
}
