package edu.campus.rooms.booking;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import edu.campus.rooms.shared.BusinessRuleException;

/** Rules that need only the requested times, not other reservations. */
@Component
public class BookingPolicy {

    private final BookingProperties properties;
    private final Clock clock;

    public BookingPolicy(BookingProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public void check(LocalDateTime start, LocalDateTime end) {
        if (start.isBefore(LocalDateTime.now(clock))) {
            throw BusinessRuleException.invalid("START_IN_PAST", "The start time has already passed.");
        }
        boolean sameDay = start.toLocalDate().equals(end.toLocalDate());
        if (!sameDay
                || start.toLocalTime().isBefore(properties.opensAt())
                || end.toLocalTime().isAfter(properties.closesAt())) {
            throw BusinessRuleException.invalid("OUTSIDE_OPENING_HOURS",
                    "Rooms are open from %s to %s.".formatted(properties.opensAt(), properties.closesAt()));
        }
        if (Duration.between(start, end).compareTo(properties.maxDuration()) > 0) {
            throw BusinessRuleException.invalid("DURATION_TOO_LONG",
                    "A reservation can last at most %d minutes.".formatted(properties.maxDuration().toMinutes()));
        }
    }
}
