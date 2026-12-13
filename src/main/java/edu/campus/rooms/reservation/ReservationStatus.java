package edu.campus.rooms.reservation;

import java.util.EnumSet;
import java.util.Set;

public enum ReservationStatus {
    CONFIRMED,
    CANCELLED;

    /** Statuses that keep the room occupied. */
    public static Set<ReservationStatus> active() {
        return EnumSet.of(CONFIRMED);
    }

    public boolean isActive() {
        return active().contains(this);
    }
}
