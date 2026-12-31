package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.RoomCategory;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;
import edu.campus.rooms.shared.FixedClockConfig;

@SpringBootTest
@Import(FixedClockConfig.class)
@Transactional
class BookingServiceTest {

    private static final LocalDateTime TEN = NOW.plusDays(1).withHour(10);

    @Autowired
    BookingService bookings;

    @Autowired
    RoomRepository rooms;

    @Autowired
    ReservationRepository reservations;

    private Long roomOf(RoomCategory category) {
        return rooms.findByCategoryOrderByNameAsc(category).getFirst().getId();
    }

    private static TimeSlot minutes(int from, int to) {
        return new TimeSlot(TEN.plusMinutes(from), TEN.plusMinutes(to));
    }

    private void assertRefused(String code, Runnable booking) {
        assertThatThrownBy(booking::run)
                .isInstanceOfSatisfying(BusinessRuleException.class, e -> assertThat(e.code()).isEqualTo(code));
    }

    @Test
    void confirmsAFreeStudyRoom() {
        Reservation saved = bookings.book(roomOf(RoomCategory.STUDY_ROOM), "student1", minutes(0, 60));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUsername()).isEqualTo("student1");
        assertThat(saved.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void aLaboratoryWaitsForApprovalButHoldsTheSlot() {
        Long lab = roomOf(RoomCategory.LABORATORY);
        Reservation saved = bookings.book(lab, "student1", minutes(0, 60));

        assertThat(saved.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertRefused("SLOT_TAKEN", () -> bookings.book(lab, "student2", minutes(0, 60)));
    }

    @Test
    void refusesAnOverlapAndKeepsTheExistingReservation() {
        Long room = roomOf(RoomCategory.STUDY_ROOM);
        Reservation existing = bookings.book(room, "student1", minutes(0, 60));

        assertRefused("SLOT_TAKEN", () -> bookings.book(room, "student2", minutes(30, 90)));

        assertThat(reservations.findAll()).containsExactly(existing);
        assertThat(existing.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void acceptsAdjacentReservations() {
        Long room = roomOf(RoomCategory.STUDY_ROOM);
        bookings.book(room, "student1", minutes(0, 60));
        bookings.book(room, "student2", minutes(60, 120));

        assertThat(reservations.count()).isEqualTo(2);
    }

    @Test
    void aCancelledReservationFreesTheRoom() {
        Long room = roomOf(RoomCategory.STUDY_ROOM);
        bookings.book(room, "student1", minutes(0, 60)).cancel("student1", NOW);

        Reservation second = bookings.book(room, "student2", minutes(0, 60));

        assertThat(second.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void refusesAnUnknownRoomAndBrokenPolicies() {
        assertRefused("ROOM_NOT_FOUND", () -> bookings.book(999L, "student1", minutes(0, 60)));
        assertRefused("DURATION_TOO_LONG",
                () -> bookings.book(roomOf(RoomCategory.STUDY_ROOM), "student1", minutes(0, 181)));
    }
}
