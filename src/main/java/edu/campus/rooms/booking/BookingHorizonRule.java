package edu.campus.rooms.booking;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.shared.BusinessRuleException;

/** A reservation can start at most 14 days from now. */
@Component
class BookingHorizonRule implements BookingRule {

    private static final int HORIZON_DAYS = 14;

    private final Clock clock;

    BookingHorizonRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void check(Room room, String username, TimeSlot slot) {
        if (slot.start().isAfter(LocalDateTime.now(clock).plusDays(HORIZON_DAYS))) {
            throw BusinessRuleException.invalid("TOO_FAR_AHEAD",
                    "A reservation can start at most %d days from now.".formatted(HORIZON_DAYS));
        }
    }
}
