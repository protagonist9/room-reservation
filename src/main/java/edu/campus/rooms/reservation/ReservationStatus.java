package edu.campus.rooms.reservation;

import java.util.EnumSet;
import java.util.Set;

public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    CANCELLED;

    /** Statuses that keep the room occupied. A pending request holds its slot. */
    public static Set<ReservationStatus> active() {
        return EnumSet.of(PENDING, CONFIRMED);
    }

    public boolean isActive() {
        return active().contains(this);
    }
}
