package edu.campus.rooms.availability;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import edu.campus.rooms.reservation.TimeSlot;

class FreeSlotsTest {

    private static LocalDateTime at(int hour) {
        return LocalDate.of(2027, 3, 2).atTime(hour, 0);
    }

    private static TimeSlot slot(int from, int to) {
        return new TimeSlot(at(from), at(to));
    }

    private static List<TimeSlot> free(TimeSlot... occupied) {
        return FreeSlots.between(at(8), at(22), List.of(occupied));
    }

    @Test
    void anEmptyDayIsOneLongSlot() {
        assertThat(free()).containsExactly(slot(8, 22));
    }

    @Test
    void aReservationSplitsTheDay() {
        assertThat(free(slot(10, 11))).containsExactly(slot(8, 10), slot(11, 22));
    }

    @Test
    void adjacentReservationsLeaveNoEmptyGap() {
        assertThat(free(slot(11, 12), slot(10, 11))).containsExactly(slot(8, 10), slot(12, 22));
    }

    @Test
    void reservationsAtTheEdgesLeaveOnlyTheMiddle() {
        assertThat(free(slot(8, 10), slot(20, 22))).containsExactly(slot(10, 20));
    }

    @Test
    void aFullDayHasNoFreeSlot() {
        assertThat(free(slot(8, 22))).isEmpty();
    }

    @Test
    void aReservationAlreadyRunningIsCutAtTheWindow() {
        assertThat(FreeSlots.between(at(9), at(22), List.of(slot(8, 10)))).containsExactly(slot(10, 22));
    }
}
