package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.RoomCategory;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;
import edu.campus.rooms.shared.FixedClockConfig;

/** A reservation can start at most 14 days from now. */
@SpringBootTest
@Import(FixedClockConfig.class)
class BookingHorizonTest {

    private static final LocalDateTime LATEST_START = NOW.plusDays(14);

    @Autowired
    BookingService bookings;

    @Autowired
    ReservationRepository reservations;

    @Autowired
    RoomRepository rooms;

    @AfterEach
    void cleanUp() {
        reservations.deleteAll();
    }

    private Reservation bookOneHourFrom(LocalDateTime start) {
        Long roomId = rooms.findByCategoryOrderByNameAsc(RoomCategory.STUDY_ROOM).getFirst().getId();
        return bookings.book(roomId, "student1", new TimeSlot(start, start.plusHours(1)));
    }

    @Test
    void exactlyFourteenDaysAheadIsAccepted() {
        assertThat(bookOneHourFrom(LATEST_START).getId()).isNotNull();
    }

    @Test
    void oneMinuteMoreIsRefused() {
        assertThatThrownBy(() -> bookOneHourFrom(LATEST_START.plusMinutes(1)))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("TOO_FAR_AHEAD"));
        assertThat(reservations.count()).isZero();
    }
}
