package edu.campus.rooms.admin;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.rooms.availability.AvailabilityService;
import edu.campus.rooms.booking.BookingService;
import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.ReservationStatus;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.RoomCategory;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;
import edu.campus.rooms.shared.FixedClockConfig;

/** Closing a room, seen from the parts of the system that depend on it. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@Transactional
class ClosedRoomTest {

    private static final TimeSlot SLOT = new TimeSlot(NOW.plusDays(1), NOW.plusDays(1).plusHours(1));
    private static final TimeSlot LATER = new TimeSlot(SLOT.end(), SLOT.end().plusHours(1));

    @Autowired
    MockMvc mvc;

    @Autowired
    AdminService admin;

    @Autowired
    BookingService bookings;

    @Autowired
    AvailabilityService availability;

    @Autowired
    RoomRepository rooms;

    @Autowired
    ReservationRepository reservations;

    @Test
    void aClosedRoomRefusesNewReservationsButKeepsExistingOnes() {
        Long room = rooms.findByCategoryOrderByNameAsc(RoomCategory.STUDY_ROOM).getFirst().getId();
        Reservation existing = bookings.book(room, "student1", SLOT);

        admin.closeRoom(room);

        assertThatThrownBy(() -> bookings.book(room, "student2", LATER))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("ROOM_CLOSED"));
        assertThat(availability.freeSlots(room, LATER.start().toLocalDate())).isEmpty();
        assertThat(existing.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        admin.reopenRoom(room);
        assertThat(bookings.book(room, "student2", LATER).getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void aRoomCannotBeClosedWhileAReservationIsRunning() {
        assertClosingIsRefused(roomReserved(1, new TimeSlot(NOW.minusMinutes(30), NOW.plusMinutes(30))));
        // The start instant already belongs to the reservation.
        assertClosingIsRefused(roomReserved(2, new TimeSlot(NOW, NOW.plusHours(1))));
    }

    @Test
    void aRoomCanBeClosedExactlyAtTheEndOfAReservation() {
        Long room = roomReserved(1, new TimeSlot(NOW.minusHours(1), NOW));

        assertThat(admin.closeRoom(room).isActive()).isFalse();
    }

    private Long roomReserved(long room, TimeSlot slot) {
        reservations.saveAndFlush(
                Reservation.confirmed(room, "student1", slot.start(), slot.end(), NOW.minusDays(1)));
        return room;
    }

    private void assertClosingIsRefused(Long room) {
        assertThatThrownBy(() -> admin.closeRoom(room))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("ROOM_IN_USE"));
        assertThat(rooms.findById(room).orElseThrow().isActive()).isTrue();
    }
    @Test
    void onlyAdministratorsCanOpenTheAdminPage() throws Exception {
        mvc.perform(get("/admin.html").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mvc.perform(get("/admin.html").with(user("student1").roles("STUDENT"))).andExpect(status().isForbidden());
    }
}
