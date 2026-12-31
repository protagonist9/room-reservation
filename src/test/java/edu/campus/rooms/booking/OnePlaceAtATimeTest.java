package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

/** A student cannot hold two overlapping reservations in different rooms. */
@SpringBootTest
@Import(FixedClockConfig.class)
class OnePlaceAtATimeTest {

    private static final LocalDate TOMORROW = NOW.toLocalDate().plusDays(1);

    @Autowired
    BookingService bookings;

    @Autowired
    ReservationRepository reservations;

    @Autowired
    RoomRepository rooms;

    private Long roomA;
    private Long roomB;

    @BeforeEach
    void findTwoRooms() {
        var studyRooms = rooms.findByCategoryOrderByNameAsc(RoomCategory.STUDY_ROOM);
        roomA = studyRooms.get(0).getId();
        roomB = studyRooms.get(1).getId();
    }

    @AfterEach
    void cleanUp() {
        reservations.deleteAll();
    }

    private Reservation book(Long room, String username, String start, String end) {
        return bookings.book(room, username,
                new TimeSlot(TOMORROW.atTime(LocalTime.parse(start)), TOMORROW.atTime(LocalTime.parse(end))));
    }

    @Test
    void anOverlapInAnotherRoomIsRefused() {
        book(roomA, "student1", "10:00", "11:00");

        assertThatThrownBy(() -> book(roomB, "student1", "10:30", "11:30"))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("ALREADY_BUSY"));
        assertThat(reservations.count()).isEqualTo(1);
    }

    @Test
    void theNextHourInAnotherRoomIsAccepted() {
        book(roomA, "student1", "10:00", "11:00");

        assertThat(book(roomB, "student1", "11:00", "12:00").getId()).isNotNull();
    }

    @Test
    void reservationsOfOtherStudentsDoNotCount() {
        book(roomA, "student1", "10:00", "11:00");

        assertThat(book(roomB, "student2", "10:30", "11:30").getId()).isNotNull();
    }

    @Test
    void administratorsAreNotLimited() {
        book(roomA, "admin", "10:00", "11:00");

        assertThat(book(roomB, "admin", "10:30", "11:30").getId()).isNotNull();
    }

    @Test
    void onlyOneOfTwoSimultaneousRequestsForDifferentRoomsWins() throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        List<String> outcomes = new ArrayList<>();

        try (var threads = Executors.newFixedThreadPool(2)) {
            List<Future<String>> futures = new ArrayList<>();
            for (Long room : List.of(roomA, roomB)) {
                Callable<String> request = () -> {
                    go.await();
                    try {
                        book(room, "student1", "10:00", "11:00");
                        return "BOOKED";
                    } catch (BusinessRuleException e) {
                        return e.code();
                    }
                };
                futures.add(threads.submit(request));
            }
            go.countDown();
            for (Future<String> future : futures) {
                outcomes.add(future.get());
            }
        }

        assertThat(outcomes).containsExactlyInAnyOrder("BOOKED", "ALREADY_BUSY");
    }
}
