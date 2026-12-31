package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

/** Reservations start and end at :00, :15, :30 or :45. */
@SpringBootTest
@Import(FixedClockConfig.class)
class QuarterHourGridTest {

    private static final LocalDate TOMORROW = NOW.toLocalDate().plusDays(1);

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

    private Reservation book(LocalTime start, LocalTime end) {
        Long roomId = rooms.findByCategoryOrderByNameAsc(RoomCategory.STUDY_ROOM).getFirst().getId();
        return bookings.book(roomId, "student1", new TimeSlot(TOMORROW.atTime(start), TOMORROW.atTime(end)));
    }

    @ParameterizedTest
    @CsvSource({"10:00, 10:15", "10:15, 10:30", "10:30, 10:45", "10:45, 11:00"})
    void timesOnTheGridAreAccepted(LocalTime start, LocalTime end) {
        assertThat(book(start, end).getId()).isNotNull();
    }

    @ParameterizedTest
    @CsvSource({
            "10:10, 11:00",    // start off the grid
            "10:00, 11:10",    // end off the grid
            "10:15:30, 11:00", // seconds count too
            "10:00, 11:15:30"
    })
    void timesOffTheGridAreRefused(LocalTime start, LocalTime end) {
        assertThatThrownBy(() -> book(start, end))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("NOT_ON_GRID"));
        assertThat(reservations.count()).isZero();
    }
}
