package edu.campus.rooms.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import edu.campus.rooms.shared.BusinessRuleException;

class TimeSlotTest {

    private static final LocalDate DAY = LocalDate.of(2027, 3, 1);

    private static TimeSlot slot(String start, String end) {
        return new TimeSlot(DAY.atTime(LocalTime.parse(start)), DAY.atTime(LocalTime.parse(end)));
    }

    @ParameterizedTest(name = "10:00-11:00 against {0}-{1}: overlaps={2}")
    @CsvSource({
            "10:30, 11:30, true",   // starts inside
            "09:30, 10:30, true",   // ends inside
            "10:15, 10:45, true",   // contained
            "09:00, 12:00, true",   // contains
            "10:00, 11:00, true",   // identical
            "10:59, 12:00, true",   // one shared minute
            "11:00, 12:00, false",  // adjacent after
            "09:00, 10:00, false",  // adjacent before
            "13:00, 14:00, false"   // separate
    })
    void detectsOverlapInBothDirections(String start, String end, boolean expected) {
        TimeSlot booked = slot("10:00", "11:00");
        TimeSlot other = slot(start, end);

        assertThat(booked.overlaps(other)).isEqualTo(expected);
        assertThat(other.overlaps(booked)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"10:00, 10:00", "11:00, 10:00"})
    void rejectsEmptyAndReversedIntervals(String start, String end) {
        assertThatThrownBy(() -> slot(start, end))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("INVALID_INTERVAL"));
    }

    @Test
    void rejectsMissingBoundaries() {
        assertThatThrownBy(() -> new TimeSlot(null, DAY.atStartOfDay())).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> new TimeSlot(DAY.atStartOfDay(), null)).isInstanceOf(BusinessRuleException.class);
    }
}
