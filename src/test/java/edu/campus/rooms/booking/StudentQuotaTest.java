package edu.campus.rooms.booking;

import static edu.campus.rooms.shared.FixedClockConfig.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import edu.campus.rooms.reservation.CancellationService;
import edu.campus.rooms.reservation.Reservation;
import edu.campus.rooms.reservation.ReservationRepository;
import edu.campus.rooms.reservation.TimeSlot;
import edu.campus.rooms.room.Room;
import edu.campus.rooms.room.RoomCategory;
import edu.campus.rooms.room.RoomRepository;
import edu.campus.rooms.shared.BusinessRuleException;
import edu.campus.rooms.shared.FixedClockConfig;

@SpringBootTest
@Import(FixedClockConfig.class)
class StudentQuotaTest {

    @Autowired
    BookingService bookings;

    @Autowired
    CancellationService cancellations;

    @Autowired
    ReservationRepository reservations;

    @Autowired
    RoomRepository rooms;

    @AfterEach
    void cleanUp() {
        reservations.deleteAll();
    }

    private Long studyRoom(int index) {
        List<Room> found = rooms.findByCategoryOrderByNameAsc(RoomCategory.STUDY_ROOM);
        return found.get(index).getId();
    }

    /** One-hour booking in the first study room, tomorrow. */
    private Reservation book(String username, int hour) {
        var start = NOW.plusDays(1).withHour(hour);
        return bookings.book(studyRoom(0), username, new TimeSlot(start, start.plusHours(1)));
    }

    private void assertQuotaReached(Runnable booking) {
        assertThatThrownBy(booking::run).isInstanceOfSatisfying(BusinessRuleException.class,
                e -> assertThat(e.code()).isEqualTo("QUOTA_REACHED"));
    }

    @Test
    void theThirdIsAcceptedAndTheFourthRefused() {
        book("student1", 9);
        book("student1", 10);
        book("student1", 11);

        assertQuotaReached(() -> book("student1", 12));
        assertThat(reservations.count()).isEqualTo(3);
        assertThatCode(() -> book("student2", 12)).doesNotThrowAnyException();
    }

    @Test
    void cancellingGivesTheQuotaBack() {
        Long first = book("student1", 9).getId();
        book("student1", 10);
        book("student1", 11);
        cancellations.cancel(first, "student1", false);

        assertThatCode(() -> book("student1", 12)).doesNotThrowAnyException();
    }

    @Test
    void finishedReservationsDoNotCount() {
        for (int day = 1; day <= 3; day++) {
            var start = NOW.minusDays(day);
            reservations.save(Reservation.confirmed(studyRoom(0), "student1", start, start.plusHours(1), start));
        }

        assertThatCode(() -> book("student1", 9)).doesNotThrowAnyException();
    }

    @Test
    void administratorsHaveNoQuota() {
        for (int hour = 9; hour < 13; hour++) {
            book("admin", hour);
        }
        assertThat(reservations.count()).isEqualTo(4);
    }

    @Test
    void simultaneousBookingsOfDifferentRoomsCannotExceedTheQuota() throws Exception {
        book("student1", 9);
        book("student1", 10);
        var start = NOW.plusDays(2);
        CountDownLatch go = new CountDownLatch(1);

        try (var threads = Executors.newFixedThreadPool(3)) {
            var results = List.of(0, 1, 2).stream().map(index -> {
                Callable<String> request = () -> {
                    go.await();
                    try {
                        bookings.book(studyRoom(index), "student1", new TimeSlot(
                                start.plusHours(index), start.plusHours(index + 1)));
                        return "BOOKED";
                    } catch (BusinessRuleException e) {
                        return e.code();
                    }
                };
                return threads.submit(request);
            }).toList();
            go.countDown();

            assertThat(List.of(results.get(0).get(), results.get(1).get(), results.get(2).get()))
                    .containsExactlyInAnyOrder("BOOKED", "QUOTA_REACHED", "QUOTA_REACHED");
        }
    }
}
