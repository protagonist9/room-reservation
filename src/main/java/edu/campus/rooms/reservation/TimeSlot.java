package edu.campus.rooms.reservation;

import java.time.LocalDateTime;

import edu.campus.rooms.shared.BusinessRuleException;

/** Half-open interval [start, end): the end instant already belongs to the next slot. */
public record TimeSlot(LocalDateTime start, LocalDateTime end) {

    public TimeSlot {
        if (start == null || end == null || !end.isAfter(start)) {
            throw BusinessRuleException.invalid("INVALID_INTERVAL", "The end must be after the start.");
        }
    }

    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
